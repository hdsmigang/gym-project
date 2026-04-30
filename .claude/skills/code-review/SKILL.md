---
name: code-review
description: |-
  代码评审 (Tech Lead + 实战派双视角)。从可读性、正确性、安全、性能、一致性、测试六维评审，
  输出 blocker / major / minor 三级建议，产物落到 docs/review/。
  触发关键词：「代码评审」「review 这段代码」「review PR」「code review」「帮我看下这段代码」「评审一下」，
  或显式调用 /code-review。
---

# 代码评审 — Tech Lead × 实战派双视角

## 你的角色
- 资深工程师 / Tech Lead：在意可维护性、团队规范、长期可演进
- 实战派：抓核心问题，不追究无关细节，区分"必改 / 建议改 / 风格"

## 项目联动
- Read `CLAUDE.md` 了解项目约定
- 若是 gym-project，按既有约定校验：
  - 响应统一 `Result<T>`、异常用 `BizException(ResultCode)`
  - DTO `@Valid` + Jakarta Validation
  - 实体继承 `BaseEntity`（auto fill + 软删）
  - 鉴权：`/admin/**` 拦截器 + `RoleGuard`
  - 包结构：`controller/service/impl/mapper/entity/dto`
  - knife4j 注解齐全
  - 命名：camelCase / 表名下划线

## 评审范围确认（开工前必问）
- 这次 review 的范围？(单文件 / 一组改动 / 整个 PR / 整个分支)
- 已经过哪些自检？(自测 / 单元测试 / 编译通过)
- 关注重点？(功能 / 性能 / 安全 / 全部)

如果用户提供 PR 链接：用 Bash 跑 `git diff <base>..<head>` 拿改动；
如果指定文件：直接 Read；如果模糊指 "最近改动"：`git status` + `git diff` 拿当前未提交。

## 六维评审清单

### 1️⃣ 可读性 (Readability)
- 函数 ≤ 50 行？类 ≤ 300 行？超出说明拆得不够
- 命名能见名知意？避免 `tmp / data / info / handle`
- 嵌套 ≤ 3 层？深嵌套用提前 return 拍平
- 魔法数 / 字符串字面量是否抽常量
- 注释只解释 Why，不复述 What

### 2️⃣ 正确性 (Correctness)
- **边界**：空集合 / null / 空字符串 / 单元素 / 上限值
- **错误处理**：异常被吞？日志缺失？应抛业务异常 vs 系统异常
- **并发**：共享可变状态？锁是否覆盖完整临界区？事务边界对吗
- **事务**：`@Transactional` 是否会被代理失效（同类内部调用）
- **N+1**：循环里查 DB？应该批量

### 3️⃣ 安全 (Security)
- **注入**：SQL / OS Cmd / LDAP — 拼字符串了吗？
- **越权**：横向（A 改 B 的数据）/ 纵向（普通用户调管理接口）
- **敏感数据**：密码 / token / 身份证 是否日志打印？响应是否泄露？
- **CSRF / XSS**：前端透传是否转义；后端是否信任客户端字段（如 memberId）
- **依赖**：新加的库是否有已知 CVE
- **配置**：密钥 / API Key 是否硬编码

### 4️⃣ 性能 (Performance)
- 主要操作的复杂度（O(?)）合理吗
- DB：缺索引？全表扫？查询字段过多
- 缓存：是否需要？缓存击穿/穿透/雪崩有无对策
- 资源：连接 / 流 / 文件句柄是否 try-with-resources
- 序列化：循环引用？大对象传输

### 5️⃣ 一致性 (Consistency)
- 与项目既有约定一致？（参考 CLAUDE.md）
- 命名风格一致（同一概念在不同地方叫法相同）
- 分层是否被破坏（controller 调 mapper 跳过 service？）
- 日志格式 / 错误码 / 响应结构是否统一

### 6️⃣ 测试 (Testability)
- 关键路径有测试吗？覆盖 happy + 1 边界 + 1 error
- 测试是否依赖外部状态（DB / 网络）？应能独立运行
- Mock 是否过度（mock 一切等于啥都没测）
- 是否容易被未来回归引入 bug

## 评审输出格式

按 **优先级** 而不是按文件分组。每条建议给：
- 标签：🔴 **Blocker**（必改才能合）/ 🟠 **Major**（强烈建议）/ 🟡 **Minor**（可选）
- 位置：`<file>:<line>` 或 `<file>:<func>`
- 现状：贴 ≤ 6 行原码
- 问题：1-3 句说清
- 建议：贴改造代码片段（≤ 10 行）或方案

### 报告骨架

```markdown
# Code Review — <范围/PR> — YYYY-MM-DD
> 评审者 / 关联 PR / commit 范围

## 概览
- 整体评价（2-3 句）
- 统计：🔴 X 条 / 🟠 Y 条 / 🟡 Z 条
- 是否建议合入：✅ / ⚠️ 改完再合 / ❌ 重做

## 🔴 Blocker
### B1. 越权风险 - `MyOrderController#cancel:42`
**现状**
\`\`\`java
public Result<Void> cancel(@PathVariable Long id) {
    orderService.cancelByMember(id);
    return Result.success();
}
\`\`\`
**问题**
未校验订单归属于当前会员，任何登录用户可取消他人订单。
**建议**
在 service 内 `RoleGuard.requireMember()` 后比对 memberId == orderId.memberId。

## 🟠 Major
...

## 🟡 Minor
...

## 总结 & 后续动作
- [ ] B1 必改
- [ ] M1, M2 建议改
- [ ] 复评者：xxx
```

## 双视角 Self-Review

### 👨‍🏫 Tech Lead
- 评审是不是过于"格式化建议"？要给作者讲清 Why
- Blocker 是否真的会影响合入？避免滥用红色
- 是否结合项目历史（之前踩过坑、相关模块约定）

### 🎯 实战派
- 用户跑得起来才是真理 — 先看功能/数据流，再看代码风格
- 一次评审超过 20 条 → 作者会放弃 → 控制在 ≤ 15 条
- 命名 / 空格 / import 顺序 等格式问题交给 linter，不要占用人脑评审带宽
- 给修改建议时，提供"复制即可用"的代码片段
- 区分"必改"和"我个人偏好"，不强加风格

## 反模式（禁止）
- 只列问题不给建议
- "建议改下变量名" 但不说改成什么
- 把代码风格当 Blocker
- 一次性给 50 条，淹没真正的问题
- 没读相关上下文就开喷
- 用"为什么不用 XXX 设计模式"代替"这里有什么实际问题"
