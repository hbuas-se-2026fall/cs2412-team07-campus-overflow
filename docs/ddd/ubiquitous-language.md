# 统一语言术语表 v1.0

> 适用范围：CampusOverflow 四个限界上下文。术语以当前代码中的类名/事件名和 `docs/错误码.md` 为准。
> 本表由团队文档整理，不代表未发生的会议签到或签字。

| 中文术语 | English | 业务定义 |
| --- | --- | --- |
| 问题 | Question | 用户发布的咨询内容，包含标题、正文、标签，是 Q&A 聚合根 |
| 回答 | Answer | 用户针对问题给出的回复，隶属于唯一问题 |
| 评论 | Comment | 对问题或回答的短文本回复，只允许一层回复 |
| 标签 | Tag | 问题主题标记，同一问题 1–5 个，规范化后小写去重 |
| 投票 | Vote | 对问题或回答的 +1/−1/撤销操作，同一用户对同一目标最多一票 |
| 赞成票 | Upvote | 值为 +1 的投票 |
| 反对票 | Downvote | 值为 −1 的投票 |
| 采纳 | Accept | 提问者或课程管理者把某条回答标记为最佳答案 |
| 已采纳答案 | Accepted Answer | 问题上被采纳的回答，最多一个 |
| 教师认证 | Endorse | 课程管理者给优质回答加“教师认证”标记 |
| 软删除 | Soft Delete | 用 `deleted_at` 标记内容删除，保留审计与数据 |
| 提问者 | Asker | 问题的作者 |
| 回答者 | Answerer | 回答的作者 |
| 课程管理者 | Course Manager | 管理员，或该课程教师/助教；可采纳、认证、发起悬赏 |
| 校园身份认证 | Verification | 管理员确认学生身份，认证后显示认证标记 |
| 角色 | Role | STUDENT / TA / TEACHER / ADMIN |
| 学号/工号 | Username | 登录凭据，4–20 位字母或数字，不对外展示 |
| 昵称 | Display Name | 公开显示名，2–20 字符，全局唯一，用于 @ 提及 |
| 课程 | Course | 课程代码、名称、学期与成员关系 |
| 课程申请 | Course Application | 学生申请加入课程，教师/助教审批（本期低优先级扩展） |
| 声誉 | Reputation | 用户贡献的长期积分，来自投票、采纳等事件 |
| 声誉账本 | Reputation Ledger | 只追加的积分流水，唯一键保证事件幂等 |
| 每日上限 | Daily Cap | 同一天正向投票所得的上限（200） |
| 徽章 | Badge | 达到采纳数或声誉阈值后授予的成就 |
| 悬赏 | Bounty | 课程管理者冻结积分为问题加码，采纳后结算给回答者 |
| 冻结积分 | Frozen Points | 发起悬赏时从可用积分中冻结的部分 |
| 排行榜 | Leaderboard | 按周/月/学期/总榜聚合的声誉排名 |
| 对账 | Reconciliation | 校验账户余额等于账本流水之和 |
| 发件箱 | Outbox | 与业务写在同一事务中的待投递事件表 |
| 集成事件 | Integration Event | 跨上下文发布的过去时业务事实 |
| 领域事件 | Domain Event | 聚合内部产生的业务事实 |
| 幂等 | Idempotency | 同一事件重复投递不会重复产生副作用 |
| 投影 | Projection | 为查询/搜索/通知维护的读模型 |
| 搜索投影 | Search Projection | Discovery 保存的问题全文检索文档 |
| 相关问题 | Related Question | 按标签 Jaccard 相似度推荐的问题 |
| 通知 | Notification | 回答、采纳、认证、悬赏、徽章、@ 提及产生的站内消息 |
| 未读数 | Unread Count | 当前用户未读通知数量 |
| 已读 | Mark Read | 仅接收者本人可把通知标记为已读 |
| @提及 | Mention | 评论正文中 `@昵称` 触发的通知 |
| 限界上下文 | Bounded Context | 按业务能力划分的独立业务边界 |
| 聚合根 | Aggregate Root | 聚合对外唯一访问入口，保护聚合内一致性 |
| 不变式 | Invariant | 业务必须始终满足的约束 |
| 值对象 | Value Object | 不可变、以值相等判断的业务概念，如 MarkdownBody、Tags |
| 仓储 | Repository | 领域层定义的持久化端口，由 infrastructure 实现 |
| 端口与适配器 | Ports and Adapters | 六边形分层：领域定义端口，基础设施提供适配器 |
| 事务性发件箱 | Transactional Outbox | 保存聚合同一事务写入事件，异步中继投递 |
| 模块化单体 | Modular Monolith | 单一部署单元内按上下文/层强约束的架构 |
| 渐进式质量门禁 | Progressive Quality Gate | 按 Sprint 扩大测试/覆盖率范围，不降低门槛 |
| 端到端测试 | End-to-End Test | 从浏览器/HTTP 到数据库的完整用户旅程 |
| 契约测试 | Contract Test | 验证上下文间 API/事件契约的测试 |
| 架构适应度函数 | Fitness Function | 用自动化测试守住架构约束（ArchUnit） |
