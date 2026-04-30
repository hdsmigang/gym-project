# Gym Management System

健身房管理系统。前后端分离：管理员维护会员/员工/器材/课程/报名订单；会员可改个人资料、报名课程、预约健身时段，并使用内置 DeepSeek 聊天获取训练与饮食建议。

## 技术栈

- **前端**：Vue 3 + Vite + TypeScript + Element Plus + Pinia + vue-router + axios
- **后端**：Spring Boot 3.2 (Java 17) + MyBatis Plus 3.5 + MySQL 8 + JWT (jjwt) + Hutool + WebFlux (DeepSeek SSE 预留) + knife4j (OpenAPI 3)

## 顶层结构

```
gym-project/
├── frontend/                       # Vue 应用 (独立目录, 可单独 cd 启动)
│   ├── package.json
│   ├── vite.config.ts              # /api 代理到 http://localhost:8080
│   └── src/{main.ts, App.vue, router/, api/request.ts, views/}
└── backend/                        # Spring Boot 单模块
    ├── pom.xml
    ├── sql/schema.sql              # 全表 DDL (gym_db)
    └── src/main/java/com/gym/
        ├── GymApplication.java
        ├── common/                 # Result / ResultCode / BizException / GlobalExceptionHandler
        ├── config/                 # MybatisPlus / WebMvc / Jwt / Knife4j / DataInitRunner
        ├── security/               # JwtUtil / JwtInterceptor / UserContext
        ├── entity/                 # BaseEntity + 业务实体
        ├── mapper/                 # MP BaseMapper
        ├── dto/<module>/           # 请求/响应 DTO 按业务模块分包
        ├── service/ + service/impl/
        └── controller/
```

## 运行

**MySQL 初始化**：先在 MySQL 中执行 `backend/sql/schema.sql`（已含 `CREATE DATABASE gym_db`），然后修改 `backend/src/main/resources/application.yml` 中数据源用户名密码与 DeepSeek API Key。

**后端**：`cd backend && mvn spring-boot:run` → `http://localhost:8080/api`
**前端**：`cd frontend && npm install && npm run dev` → `http://localhost:5173`
**接口文档**：`http://localhost:8080/api/doc.html` (knife4j)

**默认账号**：`admin / admin123`（`DataInitRunner` 启动时自动初始化或修复占位密码）

## 约定

- **包名**：`com.gym.<layer>` 或 `com.gym.<layer>.<module>`（如 `dto/auth`、`dto/member`）。
- **Controller**：所有响应包成 `Result<T>`；异常通过抛 `BizException(ResultCode)` 表达，由 `GlobalExceptionHandler` 兜底。
- **路径**：所有接口前缀 `/api`（context-path）。鉴权放行清单维护在 `WebMvcConfig#addInterceptors`：当前包含 `/auth/**`、`/error`、`/actuator/**`、knife4j/openapi 静态资源。
- **实体**：继承 `BaseEntity`（自动填充 `createTime`/`updateTime`，逻辑删除 `deleted`）。MP 配置 `map-underscore-to-camel-case=true`，DB 列用下划线、Java 字段用驼峰。
- **密码**：使用 `cn.hutool.crypto.digest.BCrypt.hashpw / checkpw`。
- **JWT**：通过 `JwtUtil#issue(userId, role, username)` 签发；`UserContext.get()` 拿当前用户。`role` 取值 `ADMIN` / `STAFF` / `MEMBER`。
- **校验**：DTO 用 `jakarta.validation` 注解；controller 形参加 `@Valid`，由 `GlobalExceptionHandler` 把字段错误展开为可读消息。
- **分页**：使用 MP `Page<T>`；分页插件已注册在 `MybatisPlusConfig`。
- **CORS**：`WebMvcConfig` 全局放开，前端通过 vite proxy 走 `/api`。

## 模块进度

- [x] 骨架（前后端目录、依赖、空启动）
- [x] 通用基础（Result/异常）+ 配置 + JWT 拦截
- [x] 鉴权（admin/member 登录、会员注册、`/me/info`）
- [x] knife4j
- [x] 会员 CRUD（管理端 + 自助）
- [x] 员工 CRUD（ADMIN 写, ADMIN/STAFF 读, 防最后一个管理员被移除）
- [x] 课程 CRUD + 浏览
- [x] 报名订单（原子占位/取消/退款）
- [x] 健身时段预约（FOR UPDATE 间隙锁防超额）
- [x] DeepSeek 聊天（SSE 流式 + 会话历史持久化）
- [x] 前端: 鉴权 store/路由守卫/双布局/全量 API/全部页面（含流式聊天）
- [ ] 器材（暂未实现）

## 接口（已就绪）

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/auth/admin/login` | 管理员/员工登录 |
| POST | `/api/auth/member/login` | 会员登录 |
| POST | `/api/auth/member/register` | 会员自助注册 |
| GET  | `/api/me/info` | 当前登录用户身份（需 token） |
| GET  | `/api/me/profile` | 当前会员完整资料（仅 MEMBER） |
| PUT  | `/api/me/profile` | 修改个人资料 |
| PUT  | `/api/me/password` | 修改密码 |
| GET  | `/api/admin/members` | 会员分页查询（ADMIN/STAFF） |
| POST | `/api/admin/members` | 新建会员 |
| GET  | `/api/admin/members/{id}` | 会员详情 |
| PUT  | `/api/admin/members/{id}` | 编辑会员 |
| PATCH | `/api/admin/members/{id}/status` | 启用/禁用 |
| POST | `/api/admin/members/{id}/reset-password` | 重置密码 |
| DELETE | `/api/admin/members/{id}` | 删除会员（逻辑） |
| GET/POST/PUT/PATCH/DELETE | `/api/admin/staff[/...]` | 员工 CRUD（ADMIN 写, ADMIN/STAFF 读） |
| GET/POST/PUT/PATCH/DELETE | `/api/admin/courses[/...]` | 课程 CRUD |
| GET | `/api/courses` / `/api/courses/{id}` | 已登录用户浏览课程 |
| POST | `/api/me/orders` | 会员报名 (`{courseId}`) |
| GET  | `/api/me/orders` | 我的订单分页 |
| POST | `/api/me/orders/{id}/cancel` | 取消订单 |
| GET  | `/api/admin/orders` | 订单管理分页 |
| POST | `/api/admin/orders/{id}/refund` | 退款 |
| GET  | `/api/me/reservations/slots` | 可预约时段列表 |
| GET  | `/api/me/reservations/availability?date=...` | 某日各时段余量 |
| POST | `/api/me/reservations` | 预约 (`{reserveDate, timeSlot, remark?}`) |
| GET  | `/api/me/reservations` | 我的预约分页 |
| POST | `/api/me/reservations/{id}/cancel` | 取消预约 |
| GET/PATCH/DELETE | `/api/admin/reservations/...` | 管理端预约（标记 USED / 删除） |
| POST | `/api/me/chat` | 非流式 AI 对话 |
| POST | `/api/me/chat/stream` | SSE 流式对话（事件: session/delta/done/error） |
| GET  | `/api/me/chat/sessions` | 我的会话列表 |
| GET  | `/api/me/chat/sessions/{sessionId}/messages` | 会话历史 |
