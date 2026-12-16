# D3 敏捷过程证据包（模板 C：C1–C4）

> 校园问答平台 CampusOverflow · 团队 07 · 2026 年 12 月
> 本目录是模板 C 规定的分件材料；同一内容的排版稿见《D3-敏捷过程证据包（模板C）.docx》。

## 团队信息

| 团队编号 / 名称 | 07 / CampusOverflow 团队 |
| --- | --- |
| 成员与 Scrum 角色 | A　袁心怡（2024166138，SM/PO）　B　夏士涵（2024121136，Developer/SM）　C　伍思源（2024180111，PO/SM） |
| 仓库地址 | https://github.com/hbuas-se-2026fall/cs2412-team07-campus-overflow |
| 版本基线 | 标签 v1.0-final；main HEAD 6192e0b（PR #13 合并）；验收基线 24bafe1（PR #12 合并） |
| 统计截止 | 2026 年 12 月 16 日（答辩前功能冻结） |
| 本包内容 | C1 产品待办列表；C2 Sprint 1–4 记录；C3 站会记录；C4 证据要求与索引 |

## 材料说明与统计口径

本包按《CampusOverflow 团队项目答辩资料模板》第五部分（模板 C）的四个小节组织，用于证明团队按迭代推进工作。包内数据全部取自仓库可复核记录：main 分支 git 历史、GitHub Pull Request、docs/backlog 下的待办与验收场景、docs/defense 下的 D4 测试报告与 D5 协作报告。凡无法从仓库直接取得的会议细节，均在下文注明整理依据，未虚构 Issue 编号、提交或测试结果。

### （一）仓库统计基线

**表 1　统计基线（main @ 6192e0b，2026-12-16）**

| 统计项 | 数值 | 口径与核验方式 |
| --- | --- | --- |
| 提交数（不含合并提交） | 113 | git shortlog -sne --no-merges main；A 68、C 35、B 10 |
| 合并提交数 | 27 | git log --merges（含跨分支同步合并） |
| Pull Request | 13（合并 6、开放 4、关闭 3） | GitHub PR 列表；见 D5 第一节 |
| GitHub Issue | 0 | 团队未启用 Issue 跟踪，追溯方式见 C4（一） |
| CI 运行次数 | 35（成功 9、失败 26） | GitHub Actions；失败主要来自文档分支误触发后端作业 |
| 提交时间分布（按 Sprint 窗口） | S1 55、S2 11、S3 29、S4 15 | git log main --no-merges --since/--until；不含合并提交 |

### （二）记录整理依据与局限

为避免“配置存在”被当成“已运行”，本包对三类数据的口径作如下约定，答辩时可逐条核对：

- 故事点与优先级：取自 docs/backlog/product-backlog.md 的 13 条故事、合计 36 点；S4 新增的管理员两条故事未估点，以工程任务计量。
- Sprint 起止：按仓库实际提交窗口回填，四个窗口分别对应需求与实现、评审与联调、声誉与门禁、部署与交付；每个 Sprint 的完成情况以当日提交与 PR 合并记录为依据。
- 燃尽图：仓库未启用 GitHub Projects 看板，故燃尽图由“故事点 + 评审会上 PO 验收日期”回填生成，并非 Insights 截图；图中实际线在 S3 段的中段走平，与提交记录一致，未做平滑美化。
- 站会记录：站会以项目群文字方式进行，本表按当日提交与 PR 活动逐条整理，日期与提交记录一一对应；原始聊天记录由 SM 导出后随包提交。
- 仓库迁移：项目由 juiceharu-lgtm/campus-overflow-team 迁入课程组织 hbuas-se-2026fall，合并提交中同时保留迁移前后两套 PR 编号（#1–#19 与 #9–#13），本包以提交 SHA 与分支名为准。

## 文件索引

| 文件 | 对应模板小节 | 内容 |
| --- | --- | --- |
| [product-backlog.md](product-backlog.md) | C1 产品待办列表 | 16 条故事、GWT 验收标准、MoSCoW 优先级、点数、Sprint、状态、负责人、PR 编号 |
| [sprint-1.md](sprint-1.md) | C2 Sprint 记录 | Sprint 1（10-22～10-27，8 点）：基本信息、计划会、燃尽图、评审会与回顾会、出勤 |
| [sprint-2.md](sprint-2.md) | C2 Sprint 记录 | Sprint 2（10-28～11-12，14 点）：同上五部分 |
| [sprint-3.md](sprint-3.md) | C2 Sprint 记录 | Sprint 3（11-13～12-10，14 点）：同上五部分 |
| [sprint-4.md](sprint-4.md) | C2 Sprint 记录 | Sprint 4（12-11～12-16，8 项工程任务）：同上五部分 |
| [standups.md](standups.md) | C3 站会记录 | 15 次站会、45 条记录，按“完成了什么/计划做什么/阻碍”三问整理 |
| [evidence.md](evidence.md) | C4 证据要求与索引 | 三项证据要求的执行情况、本包证据索引、可复核命令、已知偏差 |
| [burndown/](burndown/) | C2 燃尽图 | s1.png～s4.png，横轴日历日、虚线理想剩余、实线实际剩余 |

编制：B　夏士涵（过程记录整理）　　核对：A　袁心怡（SM/PO）、C　伍思源（PO/SM）

2026 年 12 月 16 日
