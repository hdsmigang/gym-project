# Gym Management System — 后端架构与模块详解

> 健身房管理系统后端的整体架构、分层结构、八大业务模块、关键时序图。

---

## 一、整体架构

```mermaid
flowchart TB
    FE["前端 Vue3 + Element Plus"]

    subgraph Backend["Spring Boot 3.2 (servlet) · context-path=/api"]
        direction TB
        CORS["① CORS Filter"]
        JWT["② JwtInterceptor<br/>(放行 /auth/**, knife4j 等)"]
        ADMIN["③ AdminInterceptor<br/>(/admin/** 仅 ADMIN/STAFF)"]

        subgraph CTRL["controller (REST)"]
            direction LR
            C1["AuthController<br/>MeController<br/>CourseController<br/>MyOrderController<br/>MyReservationController<br/>ChatController"]
            C2["admin/*<br/>AdminMember<br/>AdminStaff<br/>AdminCourse<br/>AdminOrder<br/>AdminReservation"]
        end

        SVC["service + service.impl<br/>(业务逻辑 / 事务边界)"]
        MAPPER["mapper (MyBatis Plus + 自定义 SQL)"]
    end

    DB[("MySQL 8")]
    DEEP[("DeepSeek API<br/>chat/completions")]

    FE -->|HTTP /api/* + Bearer JWT| CORS
    FE -.->|SSE 流式 chat| CORS
    CORS --> JWT --> ADMIN --> CTRL
    CTRL --> SVC --> MAPPER --> DB
    SVC -.->|WebClient HTTPS| DEEP
```

**请求穿透三层拦截器**：
1. **CORS** (WebMvcConfig) — 全局放开
2. **JwtInterceptor** — 解析 `Authorization: Bearer <token>` → 写入 `UserContext` (ThreadLocal)；放行清单：`/auth/**`、`/error`、`/actuator/**`、knife4j/openapi 静态资源
3. **AdminInterceptor** — 仅作用于 `/admin/**`，要求 `role ∈ {ADMIN, STAFF}`；更细的"仅 ADMIN"在 controller 用 `RoleGuard.requireAdmin()` 行内校验

---

## 二、包结构

```
com.gym
├── GymApplication.java          ← 启动类 (@SpringBootApplication + @MapperScan)
│
├── common/                      ← 跨模块基础设施（响应/异常/分页）
├── config/                      ← Bean 配置 + 配置属性绑定 + 启动初始化
├── security/                    ← 鉴权与权限（JWT + 拦截器 + 当前用户上下文）
├── util/                        ← 工具类
│
├── entity/                      ← 数据库实体（与 8 张表对应）
├── mapper/                      ← MyBatis Plus 数据访问
├── dto/<模块>/                   ← 请求/响应 DTO，按业务子包
├── service/ + service/impl/     ← 业务接口 + 实现
└── controller/                  ← REST 端点
    └── admin/                   ← 管理端专用 (走 AdminInterceptor)
```

---

## 三、横切基础设施

### A. `common/` — 通用契约

| 文件 | 职责 |
|---|---|
| `Result<T>` | 统一响应包装：`{code, message, data}`；静态方法 `success() / fail()` |
| `ResultCode` | 错误码枚举：通用 (400/401/403/404/409/500) + 业务 (1001-1005 鉴权类) |
| `BizException` | 业务异常 `RuntimeException`，构造器接收 `ResultCode` 或自定义 code+msg |
| `GlobalExceptionHandler` | `@RestControllerAdvice` 兜底：BizException→对应 code；`@Valid` 校验失败→400 + 字段错误展开；其它 Exception→500 |
| `PageVO<T>` | 分页响应：`{total, current, size, records[]}`；提供 `of(IPage)` 和 `of(IPage, mapper)` |

### B. `config/` — 配置（Bean + Properties + 启动 Runner）

| 文件 | 职责 |
|---|---|
| `MybatisPlusConfig` | 注册分页插件 `PaginationInnerInterceptor`；`MetaObjectHandler` 自动填充 `createTime`/`updateTime` |
| `WebMvcConfig` | 注册 `JwtInterceptor` (除放行列表外全拦) + `AdminInterceptor` (仅 `/admin/**`)；CORS 全局放开 |
| `JwtProperties` | 绑定 `gym.jwt.{secret, expireHours}` |
| `DeepSeekProperties` | 绑定 `gym.deepseek.{baseUrl, apiKey, model, timeoutSeconds, systemPrompt}` |
| `ReservationProperties` | 绑定 `gym.reservation.{maxPerSlot, slots[], aheadDays}` |
| `Knife4jConfig` | OpenAPI 元信息 + Bearer JWT 安全方案声明 |
| `DataInitRunner` | `CommandLineRunner`，启动时确保 admin/admin123 存在；用正则严格校验 BCrypt 格式 |

### C. `security/` — 鉴权与权限

| 文件 | 职责 |
|---|---|
| `JwtUtil` | 签发：`issue(userId, role, username)` → `String token`；解析：`parse(token)` → `CurrentUser`，过期/非法分别抛 `TOKEN_EXPIRED`/`TOKEN_INVALID` |
| `JwtInterceptor` | preHandle 解析 `Authorization` 头 → `UserContext.set(...)`；afterCompletion 清理 ThreadLocal |
| `AdminInterceptor` | 限制 `/admin/**` 只允许 `role ∈ {ADMIN, STAFF}` |
| `UserContext` | ThreadLocal 持有 `CurrentUser{userId, role, username}`；提供 `set/get/clear` |
| `RoleGuard` | 行内权限断言：`requireAdmin() / requireMember() / require(...roles)` |

### D. `util/`

| 文件 | 职责 |
|---|---|
| `BCryptCli` | 命令行工具：生成或校验 BCrypt 哈希。`mvn exec:java ... admin123` |

### E. `entity/BaseEntity` (共享父类)

所有业务实体继承它，自动获得 `createTime` / `updateTime` (auto fill) + `deleted` (`@TableLogic` 软删)。

---

## 四、业务模块（8 个）

> 命名规则：管理端走 `/api/admin/<resource>`，会员自助走 `/api/me/<resource>`，公共浏览走 `/api/<resource>`

### 模块 1️⃣ 鉴权 Auth

**作用**：登录 / 注册，签发 JWT。

| 元素 | 内容 |
|---|---|
| 表 / 实体 | `sys_gym_user` (SysUser) + `member` (Member) |
| DTO | `LoginRequest` / `LoginResponse` / `RegisterMemberRequest` |
| Service | `AuthService` → `adminLogin / memberLogin / memberRegister` |
| Controller | `AuthController` (`/auth/**`，**全部放行**) |
| 端点 | `POST /auth/admin/login` · `POST /auth/member/login` · `POST /auth/member/register` |
| 关键逻辑 | BCrypt 校验密码；status=0 拒绝；签 JWT (有效期 24h)；注册时唯一性校验 |

### 模块 2️⃣ 当前用户 Me

**作用**：登录用户的身份/资料/改密。

| 元素 | 内容 |
|---|---|
| Controller | `MeController` (`/me/**`，需 token 但任意角色) |
| 端点 | `GET /me/info` (token 解析后的精简身份)<br>`GET /me/profile` (仅 MEMBER，完整 Member)<br>`PUT /me/profile` (仅 MEMBER，受限字段更新)<br>`PUT /me/password` (仅 MEMBER，旧密码校验) |
| 复用 Service | `MemberService.myProfile / updateMyProfile / changeMyPassword` |
| 关键逻辑 | 内部用 `RoleGuard.requireMember()` 拒绝管理员调会员私有接口 |

### 模块 3️⃣ 会员 Member

**作用**：管理员维护会员；会员个人资料自助见模块 2。

| 元素 | 内容 |
|---|---|
| 表 / 实体 | `member` / `Member`（含 username/password/realName/gender/phone/email/avatar/birthday/heightCm/weightKg/membership/expireDate/status） |
| Mapper | `MemberMapper extends BaseMapper<Member>` |
| DTO (`dto/member/`) | `MemberQuery`（分页+keyword+status+membership）<br>`MemberCreateRequest`（含 password）<br>`MemberUpdateRequest`（不含账号密码）<br>`MemberStatusRequest`（启停 0/1）<br>`MemberProfileUpdateRequest`（自助更新限定字段）<br>`MemberPasswordChangeRequest`（旧+新密码） |
| Service 方法 | `page / detail / createByAdmin / updateByAdmin / changeStatus / resetPassword / delete / myProfile / updateMyProfile / changeMyPassword` |
| Controller | `admin/AdminMemberController` |
| 端点 | `GET /admin/members` · `POST /admin/members` · `GET /admin/members/{id}` · `PUT /admin/members/{id}` · `PATCH /admin/members/{id}/status` · `POST /admin/members/{id}/reset-password` · `DELETE /admin/members/{id}` |
| 关键逻辑 | 重置密码默认 `gym123456`；密码 BCrypt 加密；逻辑删除（deleted=1）；keyword 模糊匹配 username/realName/phone |

### 模块 4️⃣ 员工 Staff

**作用**：管理员/员工账号 CRUD（即 `sys_gym_user` 表）。

| 元素 | 内容 |
|---|---|
| 表 / 实体 | `sys_gym_user` / `SysUser`（与 Auth 共享） |
| DTO (`dto/staff/`) | `StaffQuery` / `StaffCreateRequest`（含 role 校验 ADMIN\|STAFF） / `StaffUpdateRequest` / `StaffStatusRequest` |
| Service 方法 | `page / detail / create / update / changeStatus / resetPassword / delete` |
| Controller | `admin/AdminStaffController` |
| 端点 | 与会员对应的 7 个 CRUD 端点，路径前缀 `/admin/staff` |
| 权限差异 | **STAFF 只读**，写操作（POST/PUT/PATCH/DELETE/重置密码）方法体内 `RoleGuard.requireAdmin()` |
| 关键逻辑 | **三道安全闸**防止管理员断头：<br>① 删自己 → 拒<br>② 关闭最后一个启用 ADMIN → 拒<br>③ 把最后一个 ADMIN role 改成 STAFF → 拒 |

### 模块 5️⃣ 课程 Course

**作用**：教练课程的全生命周期管理 + 用户浏览。

| 元素 | 内容 |
|---|---|
| 表 / 实体 | `course` / `Course`（name/coachId/description/capacity/enrolled/startTime/endTime/location/price/status） |
| Mapper | `CourseMapper`，含两个**关键原子 SQL**：<br>`tryReserveSeat(id)` — `UPDATE ... SET enrolled=enrolled+1 WHERE status='OPEN' AND enrolled<capacity` (返回影响行数 0 或 1)<br>`releaseSeat(id)` — `enrolled = GREATEST(enrolled-1, 0)` |
| DTO (`dto/course/`) | `CourseQuery`（含名称/教练/状态/起止时段过滤）<br>`CourseCreateRequest`（必填 startTime/endTime/capacity/price）<br>`CourseUpdateRequest` / `CourseStatusRequest`（OPEN/CLOSED/FINISHED） |
| Service 方法 | `page / detail / create / update / changeStatus / delete`；内部 `fillCoachNames(list)` 批量补教练名 |
| Controller | `CourseController` (公共浏览) + `admin/AdminCourseController` (管理) |
| 端点 | **公共**：`GET /courses` (默认仅 OPEN) · `GET /courses/{id}`<br>**管理**：`GET/POST/PUT /admin/courses[/{id}]` · `PATCH /admin/courses/{id}/status` · `DELETE /admin/courses/{id}` |
| 关键逻辑 | 编辑时校验 `capacity ≥ enrolled`、`endTime > startTime`；coachName 由 service enrich，避免 N+1 |

### 模块 6️⃣ 报名订单 CourseOrder

**作用**：会员报名课程产生订单；可取消；管理员可退款。

| 元素 | 内容 |
|---|---|
| 表 / 实体 | `course_order` / `CourseOrder`（orderNo/memberId/courseId/amount/status/payTime） |
| Mapper | `CourseOrderMapper` (无自定义 SQL) |
| DTO (`dto/order/`) | `OrderEnrollRequest`(`courseId`) · `OrderQuery`(分页+status+memberId+courseId+orderNo) |
| Service 方法 | `enroll / cancelByMember / myOrders / adminPage / detail / refund`；私有 `enrich` 补 memberName/courseName/courseStartTime |
| Controller | `MyOrderController` (`/me/orders`) + `admin/AdminOrderController` (`/admin/orders`) |
| 端点 | **会员**：`POST /me/orders` · `GET /me/orders` · `GET /me/orders/{id}` · `POST /me/orders/{id}/cancel`<br>**管理**：`GET /admin/orders` · `GET /admin/orders/{id}` · `POST /admin/orders/{id}/refund` |
| 关键业务规则 | 报名前**幂等检查**（同会员同课程 PAID 已存在 → 拒）<br>`tryReserveSeat` **原子占座**（影响行数=0 → "已满或已关闭"）<br>开课时间已过 → 不可报名 / 不可取消<br>取消/退款 → `releaseSeat` 释放占位<br>订单号 = `yyyyMMddHHmmss + 6 位随机` |

### 模块 7️⃣ 健身预约 Reservation

**作用**：会员预约固定时段（如 09:00-10:00）使用场馆。

| 元素 | 内容 |
|---|---|
| 表 / 实体 | `reservation` / `Reservation`（memberId/reserveDate/timeSlot/status/remark） |
| Mapper | `ReservationMapper`，关键 SQL：<br>`lockAndCount(date, slot)` — `SELECT COUNT(*) ... WHERE date=? AND slot=? FOR UPDATE`（间隙锁防超额）<br>`countByDate(date)` — 当日各时段已约人数聚合 |
| 配置 | `ReservationProperties`：`maxPerSlot=30` / `aheadDays=7` / `slots=[10 个时段]` |
| DTO (`dto/reservation/`) | `ReservationCreateRequest`(date+slot+remark) · `ReservationQuery` · `AvailabilityVO`(date+maxPerSlot+slots[]{slot,booked,remaining}) |
| Service 方法 | `availability / book / cancelByMember / myReservations / adminPage / markUsed / deleteByAdmin` |
| Controller | `MyReservationController` (`/me/reservations`) + `admin/AdminReservationController` (`/admin/reservations`) |
| 端点 | **会员**：`GET /me/reservations/slots` · `GET /me/reservations/availability?date=` · `POST /me/reservations` · `GET /me/reservations` · `POST /me/reservations/{id}/cancel`<br>**管理**：`GET /admin/reservations` · `PATCH /admin/reservations/{id}/used` · `DELETE /admin/reservations/{id}` |
| 关键业务规则 | timeSlot 必须命中配置列表；最早今天，最晚 `今天+aheadDays-1`；同会员同 (date, slot) 不可重复预约；并发安全靠 `FOR UPDATE` 行+间隙锁 |

### 模块 8️⃣ AI 聊天 Chat

**作用**：会员通过 DeepSeek 获取训练/饮食建议（流式 + 非流式）+ 会话历史。

| 元素 | 内容 |
|---|---|
| 表 / 实体 | `chat_message` / `ChatMessage`（memberId/sessionId/role/content/createTime；**不继承 BaseEntity**，无 update_time/deleted） |
| Mapper | `ChatMessageMapper`，含原生 SQL：`listSessions(memberId)` 返回 `(sessionId, lastTime, firstTime, msgCount)` 概览，按最后活跃倒序 |
| 配置 | `DeepSeekProperties`（baseUrl/apiKey/model/timeoutSeconds/systemPrompt） |
| DTO (`dto/chat/`) | `ChatRequest`(sessionId?, message) · `ChatResponse`(sessionId, reply) |
| 客户端 | `DeepSeekClient`（`@Component` + WebClient）<br>`chat(messages)` — 非流式，返回完整 reply<br>`chatStream(messages)` — 返回 `Flux<ServerSentEvent<String>>` |
| Service 方法 | `chat / streamChat(SseEmitter) / mySessions / sessionMessages`；私有 `buildMessages` 拼最近 20 条 + system prompt |
| Controller | `ChatController` (`/me/chat`) |
| 端点 | `POST /me/chat` (非流式) · `POST /me/chat/stream` (SSE) · `GET /me/chat/sessions` · `GET /me/chat/sessions/{sessionId}/messages` |
| 关键业务规则 | sessionId 为空时后端用 UUID 生成，第一帧 `event:session` 推回前端<br>SSE 三类事件：`session / delta / done`，出错另发 `error`<br>用户消息**调用前**落库；assistant **流结束才**落库（中断不落半段）<br>未配置 API Key → 直接拒（避免泄漏堆栈） |

---

## 五、关键时序图

### 5.1 登录 + 拦截器穿透

```mermaid
sequenceDiagram
    autonumber
    participant FE as 前端
    participant CORS as CORS Filter
    participant JWT as JwtInterceptor
    participant ADM as AdminInterceptor
    participant CTRL as AuthController
    participant SVC as AuthService
    participant DB as MySQL

    FE->>CORS: POST /api/auth/admin/login {username,password}
    CORS->>JWT: 路径匹配 /auth/** → 放行
    Note over JWT: 不解析 token, 不写 UserContext
    JWT->>ADM: 路径不匹配 /admin/** → 跳过
    ADM->>CTRL: adminLogin(req)
    CTRL->>SVC: adminLogin(req)
    SVC->>DB: SELECT * FROM sys_gym_user WHERE username=?
    DB-->>SVC: SysUser{password=BCrypt(...), status=1, role=ADMIN}
    SVC->>SVC: BCrypt.checkpw(req.password, u.password)
    alt 校验失败
        SVC-->>CTRL: throw BizException(USERNAME_OR_PASSWORD_ERROR)
        CTRL-->>FE: {code:1001, message:"账号或密码错误"}
    else 校验通过
        SVC->>SVC: JwtUtil.issue(userId, role, username)
        SVC-->>CTRL: LoginResponse{token, userId, role, ...}
        CTRL-->>FE: {code:0, data:{token:"eyJ...", role:"ADMIN", ...}}
    end
```

### 5.2 已登录请求穿透（带 token 的业务请求）

```mermaid
sequenceDiagram
    autonumber
    participant FE as 前端
    participant CORS as CORS Filter
    participant JWT as JwtInterceptor
    participant ADM as AdminInterceptor
    participant UC as UserContext (ThreadLocal)
    participant CTRL as AdminMemberController
    participant SVC as MemberService

    FE->>CORS: GET /api/admin/members?page=1<br/>Header: Authorization: Bearer eyJ...
    CORS->>JWT: 转入拦截器
    JWT->>JWT: 解析 token (jjwt)
    alt token 非法 / 过期
        JWT-->>FE: {code:1004 或 1005}
    else 解析成功
        JWT->>UC: set(CurrentUser{42, ADMIN, "admin"})
        JWT->>ADM: 放行
        ADM->>UC: get() → role=ADMIN ∈ {ADMIN, STAFF}
        ADM->>CTRL: 放行 → page(query)
        CTRL->>SVC: page(query)
        SVC-->>CTRL: PageVO<Member>
        CTRL-->>FE: {code:0, data:{...}}
        Note over JWT: afterCompletion: UserContext.clear()
    end
```

### 5.3 会员报名课程（原子占座）

```mermaid
sequenceDiagram
    autonumber
    participant FE as 前端
    participant CTRL as MyOrderController
    participant SVC as CourseOrderService
    participant CM as CourseMapper
    participant OM as CourseOrderMapper
    participant DB as MySQL

    FE->>CTRL: POST /api/me/orders {courseId:5}
    CTRL->>SVC: enroll(req)
    SVC->>SVC: RoleGuard.requireMember()
    SVC->>CM: selectById(5)
    CM->>DB: SELECT * FROM course WHERE id=5
    DB-->>CM: Course{status=OPEN, enrolled=18, capacity=20, startTime=...}
    CM-->>SVC: course
    Note over SVC: 校验状态=OPEN, 未开课
    SVC->>OM: selectCount(memberId=42 AND courseId=5 AND status='PAID')
    alt 已存在 PAID 订单
        OM-->>SVC: count=1
        SVC-->>FE: {code:409, "已报名该课程"}
    else 未报名
        OM-->>SVC: count=0
        SVC->>CM: tryReserveSeat(5)
        CM->>DB: UPDATE course SET enrolled=enrolled+1<br/>WHERE id=5 AND status='OPEN' AND enrolled<capacity
        alt 影响行=0 (已满或已关闭)
            DB-->>CM: 0
            SVC-->>FE: {code:409, "课程已满或已关闭"}
        else 影响行=1
            DB-->>CM: 1
            SVC->>OM: insert(order{orderNo, memberId, courseId, amount, status:PAID, payTime})
            OM->>DB: INSERT INTO course_order ...
            SVC-->>CTRL: order
            CTRL-->>FE: {code:0, data:{orderNo:"20260423...", ...}}
        end
    end
```

### 5.4 健身预约（FOR UPDATE 间隙锁防超额）

```mermaid
sequenceDiagram
    autonumber
    participant FE as 前端
    participant CTRL as MyReservationController
    participant SVC as ReservationService
    participant RM as ReservationMapper
    participant DB as MySQL (RR 隔离)

    Note over FE,DB: 假设 maxPerSlot=30, 当前 slot 已预约 29 人

    FE->>CTRL: POST /api/me/reservations {date:'2026-04-25', slot:'09:00-10:00'}
    CTRL->>SVC: book(req) [事务开启]
    SVC->>SVC: RoleGuard.requireMember() + 日期/slot 校验
    SVC->>RM: lockAndCount(date, slot)
    RM->>DB: SELECT COUNT(*) FROM reservation<br/>WHERE date=? AND slot=? AND status='BOOKED'<br/>FOR UPDATE
    Note over DB: RR 隔离下对该 (date,slot) 范围加间隙锁<br/>并发的同 (date,slot) INSERT 被串行化
    DB-->>RM: count=29
    RM-->>SVC: 29

    alt count >= maxPerSlot
        SVC-->>FE: {code:409, "该时段已约满"}
    else 还有名额
        SVC->>RM: selectCount(memberId, date, slot, status=BOOKED)
        alt 重复预约
            RM-->>SVC: 1
            SVC-->>FE: {code:409, "已预约该时段"}
        else 可预约
            RM-->>SVC: 0
            SVC->>RM: insert(reservation)
            RM->>DB: INSERT INTO reservation ...
            DB-->>RM: ok
            Note over DB: 事务提交 → 间隙锁释放
            SVC-->>CTRL: reservation
            CTRL-->>FE: {code:0, data:{...}}
        end
    end
```

### 5.5 AI 聊天 SSE 流式

```mermaid
sequenceDiagram
    autonumber
    participant FE as 前端 (fetch + ReadableStream)
    participant CTRL as ChatController
    participant SVC as ChatServiceImpl
    participant DB as ChatMessageMapper
    participant DSC as DeepSeekClient (WebClient)
    participant DS as DeepSeek API

    FE->>CTRL: POST /api/me/chat/stream<br/>{sessionId?, message}
    CTRL->>CTRL: new SseEmitter(0L)
    CTRL->>SVC: streamChat(req, emitter)
    SVC->>SVC: RoleGuard.requireMember()<br/>sessionId = sessionId ?? UUID()
    SVC->>DB: insert(role:user, content:message)
    SVC->>DB: 拉最近 20 条历史
    DB-->>SVC: history
    SVC->>SVC: buildMessages = [system_prompt, ...history]

    SVC-->>FE: SSE event: session\ndata: <sessionId>

    SVC->>DSC: chatStream(messages)
    DSC->>DS: POST /chat/completions (stream:true)
    DS-->>DSC: SSE chunk: data: {"choices":[{"delta":{"content":"你"}}]}
    DSC-->>SVC: ServerSentEvent<String>
    SVC-->>FE: SSE event: delta\ndata: 你
    DS-->>DSC: data: {"delta":{"content":"好"}}
    DSC-->>SVC: ...
    SVC-->>FE: SSE event: delta\ndata: 好

    Note over DS,SVC: 持续推送多个 delta...

    DS-->>DSC: data: [DONE]
    DSC-->>SVC: 流结束
    SVC->>DB: insert(role:assistant, content:累积全文)
    SVC-->>FE: SSE event: done\ndata: ""
    SVC->>SVC: emitter.complete()

    Note over FE: 前端接收 done 后停止 typing cursor
```

### 5.6 失败路径示例：DeepSeek 调用异常

```mermaid
sequenceDiagram
    participant FE as 前端
    participant SVC as ChatServiceImpl
    participant DSC as DeepSeekClient
    participant DS as DeepSeek API

    FE->>SVC: streamChat
    SVC->>DSC: chatStream
    DSC->>DS: POST /chat/completions
    DS-->>DSC: 401 Unauthorized (key 失效)
    DSC->>DSC: onErrorResume → BizException("DeepSeek 流式调用失败")
    DSC-->>SVC: Flux.error(BizException)
    SVC-->>FE: SSE event: error\ndata: <错误信息>
    SVC->>SVC: emitter.completeWithError(err)
    Note over SVC: assistant 消息不落库, 用户消息已落库<br/>下次重试可见上下文连续
```

---

## 六、待开发模块：器材 Equipment

| 现状 | 详情 |
|---|---|
| 表已建 | `equipment` (id/name/category/brand/location/purchase_date/status `NORMAL\|REPAIR\|SCRAPPED`/remark + BaseEntity 字段) |
| 实体 | ❌ 无 |
| Mapper | ❌ 无 |
| Service | ❌ 无 |
| Controller | ❌ 无 |
| 接口 | ❌ 无 |

只有 schema 占位，业务全空。如做"器材租借"需要从需求分析开始（建议运行 `/requirement-analysis`）。

---

## 七、外部依赖一览

| 依赖 | 用途 | 当前状态 |
|---|---|---|
| MySQL 8 | 主存储 | ✅ 已接入 |
| DeepSeek HTTPS API | AI 聊天后端，OpenAI 兼容协议 | ✅ 已接入 |
| Redis | 分布式缓存 / 锁 | ❌ 未引入 |
| Kafka / RabbitMQ | 异步消息 | ❌ 未引入 |
| 对象存储 (OSS/COS) | 头像、附件 | ❌ 未引入 |

---

## 八、典型请求穿透文字版

以"会员报名课程"为例（对应 5.3 时序图）：

```
POST /api/me/orders {courseId: 5}
   │
   ▼ ① WebMvcConfig: CORS 通过
   ▼ ② JwtInterceptor: 解析 Bearer → UserContext.set(MEMBER, id=42)
   ▼ ③ AdminInterceptor: 路径不匹配 /admin/**, 跳过
   │
   ▼ MyOrderController#enroll(req)
   │
   ▼ CourseOrderService#enroll
   │     - RoleGuard.requireMember()  → 当前用户不是 MEMBER 抛 FORBIDDEN
   │     - courseMapper.selectById(5) → 检查存在/状态 OPEN/未开课
   │     - orderMapper.selectCount(...) → 同会员同课程已 PAID 抛 CONFLICT
   │     - courseMapper.tryReserveSeat(5) → 原子 +1，影响行=0 抛 CONFLICT("已满")
   │     - orderMapper.insert(order)  → 写入订单
   │
   ▼ Result.success(order) → JSON {code:0, data:{...}}
   ▼ JwtInterceptor.afterCompletion: UserContext.clear()
```

---

## 九、相关文档

- 项目说明 / 约定 / 模块进度：[CLAUDE.md](./CLAUDE.md)
- 接口在线文档（启动后端后）：http://localhost:8080/api/doc.html
- 前端入口：http://localhost:5173

> 本文档由 Claude Code 协助梳理，最后更新：2026-04-23。
