# D3 敏捷过程证据包 · 索引

> 团队：**cs2412-team07 / CampusOverflow**  
> 代码验收基线：`v1.0-final` / `6192e0b`（D3 上传时 main 为 docs-only `10736dd`）  
> 历史仓库：`juiceharu-lgtm/campus-overflow-team`（原始开发 PR/Issue）  
> 采集时间：**2026-12-15 23:50 – 2026-12-16 00:20（Asia/Shanghai）**

## 一句话结论

Product Backlog 有 **13 个故事、36 SP**，按故事状态完成 **33/36 SP**（US-003 部分完成）。  
**没有找到真实 GitHub Projects 看板**，两个仓库的 Projects 页面都显示 “No projects found”；因此没有看板截图，也没有可用的燃尽图历史数据。  
现有 Sprint 1–4 的任务分配只能从 `docs/backlog/sprint-backlog.md`、旧仓库 PR/Issue 和最终 main 追溯；**会议纪要和逐日燃尽数据缺失**，本包没有补造。

## 目录

| 路径 | 内容 |
| --- | --- |
| [D3-敏捷过程证据包.md](D3-敏捷过程证据包.md) | 按模板 C 整理的正文：角色、Backlog、Sprint、Gherkin、章程、复盘、缺项 |
| [D3-敏捷过程证据.xlsx](D3-敏捷过程证据.xlsx) | 可筛选工作簿：Backlog、Sprint、31 个任务、34 个 PR、看板/Issue、燃尽图、会议、缺项、截图索引 |
| [sprints/](sprints/) | Sprint 0–4 的任务、负责人、状态与证据 |
| [burndown/README.md](burndown/README.md) | 为什么没有燃尽图、需要哪些数据 |
| [meetings/README.md](meetings/README.md) | 具体缺哪一轮、哪份会议记录 |
| [screenshots/](screenshots/) | 真实 GitHub 页面截图（Projects/PR/Issue/Commits） |
| [screenshots/README.md](screenshots/README.md) | 每张截图的 URL、证明内容和局限 |

## 已核实事实

### 1. Projects / Issues / Milestones

| 对象 | 结果 | 证据 |
| --- | --- | --- |
| 当前仓库 Projects | **No projects found** | [01-current-projects.png](screenshots/01-current-projects.png) |
| 旧仓库 Projects | **No projects found** | [02-legacy-projects.png](screenshots/02-legacy-projects.png) |
| 当前仓库 Issues | 0 个 | REST API 快照；无 Issue 截图可截 |
| 旧仓库 Issues | 1 个 open：#13 `[S1][B] 测试规范、领域事件规范文档编写 & Identity模块PR Review` | [07-legacy-issue-13.png](screenshots/07-legacy-issue-13.png) |
| 两个仓库 Milestones | 0 个 | REST API 快照 |
| 当前仓库 PR | 13 个，全部 closed（#12/#13 已 merged） | [03-current-pulls.png](screenshots/03-current-pulls.png) |
| 旧仓库 PR | 21 个，其中 5 个仍 open（#14/#18/#20/#21/#22） | [04-legacy-pulls.png](screenshots/04-legacy-pulls.png) |

**结论：没有可截图的真实看板。** 本包没有把 PR 列表或 Markdown 表写成“当时的看板截图”。

### 2. Backlog 与完成度

| 指标 | 数值 |
| --- | --- |
| 用户故事 | 13 个（US-001～US-013） |
| 总故事点 | 36 SP |
| 完成 | 33 SP（91.7%） |
| 部分完成 | US-003（3 SP，仅状态流转/审计，不自动写课程成员表） |
| Sprint 计划 | S1 8、S2 14、S3 14；S0/S4 为过程与交付阶段，0 SP |

> 现有 D3 草稿曾写 36/36，但它同时把 US-003 标为“部分完成”，两者矛盾。本包按故事状态采用 **33/36**，不沿用未解释的 100%。

### 3. Sprint 1–4 证据

- [Sprint-0.md](sprints/Sprint-0.md)：环境/角色/章程，PR #1/#2/#6/#7；看板/章程/B 文档缺失。
- [Sprint-1.md](sprints/Sprint-1.md)：Identity 增量，旧仓库 PR #11；US-003 部分；Issue #13 open。
- [Sprint-2.md](sprints/Sprint-2.md)：Q&A，旧仓库 PR #15/#16/#17/#19；迁移 PR #3。
- [Sprint-3.md](sprints/Sprint-3.md)：Reputation/Discovery，旧仓库 PR #12/#4；当前 PR #10；D4。
- [Sprint-4.md](sprints/Sprint-4.md)：前端/CI/E2E/交付，旧仓库 PR #5；当前 PR #12/#13；D4/D6/D7。

任务总数 **31**，其中 S0 7、S1 4、S2 4、S3 6、S4 10。逐项责任人/状态见 [Excel 04-Sprint任务](D3-敏捷过程证据.xlsx)。

### 4. 燃尽图

- 未找到已有燃尽图。
- 只有 Sprint 汇总、故事点、PR 日期；**没有每日剩余量/每日完成记录**。
- 按“没有历史工作量就不猜每日剩余量”的要求：**未生成燃尽图**。
- 详见 [burndown/README.md](burndown/README.md)。

### 5. 会议记录

未找到 Sprint Planning / Review / Retrospective / Daily Standup 的带日期纪要或截图。  
已有 `user-story-map.png`、`event-storm.md`、`sprint-backlog.md`、`team-charter-v1-draft.md` 是**产出/草案**，不能替代会议记录。  
逐轮缺项见 [meetings/README.md](meetings/README.md)。

### 6. 角色口径冲突（必须确认）

- 旧 D3 草稿写：A=PO、C=SM。
- 仓库 `team-work-allocation-v1.md` 只写 A 需求建模/后端、B 测试/Reputation、C Discovery/前端/交付，没有正式 PO/SM 任命记录。
- 伍思源本人最新声明：**Product Owner（整个项目）**。
- 本包按“本人声明 + 仓库分工”整理为：
  - A：需求建模 / Q&A、Identity 后端开发
  - B：测试与质量负责人
  - C（伍思源）：**Product Owner / 工程与交付**
- 正式 PO/SM 任命记录仍列为 P1 缺项；提交前需团队确认，避免 D3/D8/角色承诺书互相矛盾。

## 提交前必须补的 P0

1. **真实 GitHub Projects 看板截图**（含迭代名、任务、负责人、状态）；当前两个仓库都没有 Projects。
2. **Sprint 1–4 的 Planning/Review/Retro 会议记录**（日期、参与人、纪要）。
3. **燃尽图或每日剩余量数据**；没有就保留“未生成”，不要补造。
4. **团队章程正式版/DoD 签字**；当前只有 draft。
5. **B 的 hello/角色承诺书**；仓库缺失。
6. **角色口径确认**：PO/SM 到底是谁；旧稿与本人声明冲突。

## 复核方式

- Excel：打开 `D3-敏捷过程证据.xlsx`，先看 `00-索引`，再按 sheet 查看。
- 截图：`screenshots/` 下均是公开 GitHub 页面，可对照 URL 复核。
- 数据核对：2026-12-15 通过 GitHub REST API 读取 PR/Issue 元数据；本包只引用可公开复核的 PR/Issue URL，不把 API 快照当作看板。
- 不修改业务代码，不移动 `v1.0-final`；本包只是 docs/defense 下的证据归档。


