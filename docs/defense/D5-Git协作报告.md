# D5 · Git / GitHub 协作报告

团队编号：07　　团队名称：CampusOverflow　　最终标签：v1.0-final（main HEAD `6192e0b`，PR #13 合并）；验收基线 `24bafe1`（PR #12 合并）

本报告依据仓库 main 分支实际记录，说明团队的分工、分支与提交规范、Code Review 与合并过程，作为个人技术贡献的核验依据。统计口径以仓库根目录下的 git 与 GitHub CLI 命令结果为准。

## 一、仓库基本信息

| 项目 | 内容 |
| --- | --- |
| 仓库地址 | https://github.com/hbuas-se-2026fall/cs2412-team07-campus-overflow |
| 最终版本 | main HEAD `6192e0b`（PR #13 合并）；v1.0-final 标签已创建，指向 6192e0b；验收基线 `24bafe1`（PR #12 合并）。 |
| main 分支保护规则 | 课程要求 main 为受保护分支：禁止直接推送、合并须经至少 1 名非作者成员批准、合并前持续集成须通过。当前仓库 ruleset 尚未检出保护规则，设置页截图待仓库管理员配置后补（Settings → Branches）。 |
| 总提交数（不含合并提交） | 121（含合并提交共 150）。按 `git shortlog -sn --no-merges main` 统计；GitHub Insights 按账号归并同一账号的多个 Git 署名，与命令行按署名拆分口径略有差异。 |
| 合并的 PR 数 / 关闭的 Issue 数 | 8 / 0。PR 共 15 个：已合并 8（#3、#7、#9、#10、#12、#13、#14、#15），未合并关闭 7（#1、#2、#4、#5、#6、#8、#11），开放 0。团队未启用 Issue 跟踪，用户故事通过 PR 标题、分支名与产品 Backlog 互相追溯。 |

## 二、分支策略

团队采用 GitHub Flow：main 为长期主干，功能、修复与测试改动在短生命周期的分支上完成，经 Pull Request 评审与 CI 通过后合回 main。分支从 main 切出，合并后删除，不在主干上累积长期分支。

分支命名遵循“类型/标识-主题”的形式，便于从分支名看出改动方向与对应需求：

- `feature/US-12-post-question`：新功能分支，编号对应用户故事；
- `fix/45-vote-count`：缺陷修复分支，编号对应缺陷或 PR；
- `test/answer-acceptance-guard`：测试补充分支；
- `docs/`、`chore/`、`ci/`：文档、工程杂项与流水线改动分支。

工作流上，每位成员在自己的分支提交；PR 描述中写明对应的用户故事或待办，评审通过且三作业（后端构建验证、前端构建、镜像构建）通过后由非作者成员合并。

## 三、提交规范

提交信息采用约定式提交（Conventional Commits），格式为 `type(scope): 描述 (#Issue)`。一次提交只做一件事并能通过编译，建议“写测试 / 让测试通过 / 重构”分别提交，便于评审看到 TDD 过程。

- type ∈ feat | fix | test | refactor | docs | chore | ci | perf | style；
- scope ∈ identity | qa | reputation | discovery | shared | bootstrap | frontend | ci | docs；
- 示例：`test(reputation): 覆盖赞改踩 -12 的声誉增量 (#31)`；`fix(qa): 已删除回答不能被采纳 (#40)`。

禁止提交 `target/`、`node_modules/`、`.idea/`、`.env` 与真实密钥（已在 `.gitignore` 中）；不使用 `update`、`修改了一些东西`、`final version 2`、单次跨三个上下文的大提交等模糊信息。

## 四、成员贡献统计

下表为成员分工与贡献概览。提交数为不含合并提交的本地 git 统计；Review 次数为对他人 PR 的 Approve 次数。代码行数受格式化、自动生成代码与依赖文件影响较大，只作参考，不作为主要依据。

| 成员 | 提交数（不含合并） | 合并的 PR 数 | 参与 Review 的 PR 数 | 有实质意见的 Review 数 | 关闭 Issue 数 | 主要负责模块 / 目录 |
| --- | --- | --- | --- | --- | --- | --- |
| A　袁心怡 `SophiaYuan11701` | 71 | #9 | #10、#12、#13（3） | 3 | 0 | co-identity、co-qa：身份与会话、选课审批、提问/回答/投票/评论 |
| B　夏士涵 `ashy069` | 13 | #10 | #9（1） | 1 | 0 | co-reputation、测试与覆盖率门禁：声誉账户、悬赏、只追加流水、架构与覆盖率约束 |
| C　伍思源 `juiceharu-lgtm` | 37 | #3、#7、#12、#13 | #9、#10（2） | 2 | 0 | co-discovery、前端、CI/CD 与交付归档：检索与通知、六个前端页面、流水线与材料归档 |

## 五、统计命令

在仓库根目录运行以下命令获取统计数据（需安装并登录 GitHub CLI）：

```bash
# 每人提交数（不含合并提交）
git shortlog -sne --no-merges main

# 已合并 PR 按作者统计
gh pr list --state merged --limit 500 \
  --json author --jq '.[].author.login' | sort | uniq -c

# 每人提交的 Review 次数
gh pr list --state merged --limit 500 --json number --jq '.[].number' \
  | xargs -I % gh api repos/{owner}/{repo}/pulls/%/reviews \
  --jq '.[].user.login' | sort | uniq -c

# 按日期统计提交分布
git log --no-merges --date=short --pretty=format:'%ad' main | sort | uniq -c
```

本次（main @ 0f38d8b，2026-12-16）实测：不含合并提交共 121，A 71、C 37、B 13；PR 15 个（merged 8、open 0、未合并关闭 7），Issue 0；最近 main 推送与 PR 合并运行均成功，早期文档分支误触发后端作业产生的失败已按路径过滤，明细见仓库 Actions 页与截图。

## 六、Code Review 示例

选取两个有实质修改的评审记录。评审意见聚焦错误码与权限校验、门禁配置与事件一致性；修改提交 hash 见表。

| PR | 作者 | 评审人 | 评审意见摘要 | 作者的修改 | 修改提交 |
| --- | --- | --- | --- | --- | --- |
| #9 | A　SophiaYuan11701 | B　ashy069<br>C　juiceharu-lgtm | ① 错误码归位：自投票返回 422（QA-1015）、编辑/删除越权返回 403（QA-3002/3003）等码值与状态须对应；② 应用层越权校验以 Actor 判定身份，不能依赖前端隐藏；③ 补自建应用层单元测试；④ Markdown 正文走工厂方法统一校验，不在领域内重复解析。 | 按意见归位码值与权限校验、补齐应用层单测、接入 Markdown 工厂校验；在分支 fix/identity-qa-review-fixes 上提交，#9 合并提交 c7b61d2（经 #10、#12 链路进入 main）。 | c7b61d2 |
| #10 | B　ashy069 | C　juiceharu-lgtm<br>A　SophiaYuan11701 | 核对覆盖率门禁配置（forkCount 与门禁触发条件）是否真实生效；声誉事件与事务性发件箱的发布顺序、幂等性是否一致；后端、前端、镜像三检查全绿后方可合并。 | 排查门禁静默失效问题，对齐声誉事件发布与发件箱记录；三作业全绿后由 C 合并入 main，合并提交 9a6e95d。 | 9a6e95d |

## 七、提交时间分布

提交节奏与 Sprint 计划对应：S0/S1（10-22～11-03）集中在仓库迁移、身份与会话扩展；S3（12-08～12-10）集中在声誉与问答修复；S4（12-14～12-15）集中在部署修复、端到端证据与材料归档。按作者统计（不含合并提交）：A 71、C 37、B 13，提交分散在各自负责的迭代阶段，不存在期末单次集中提交。

GitHub Insights 中 Contributors 与 Commit activity 的截图待补（仓库 Insights → Contributors / Commit activity），用于佐证上述提交分布。

## 八、协作问题复盘

**案例一：覆盖率门禁一度“假通过”。**

- 原因：前三周后端流水线虽显示绿灯，但覆盖率门禁配置（forkCount 与门禁触发条件）失效，未产出真实覆盖率数据，仅凭绿勾误判达标。
- 解决：排查并修正覆盖率配置，补齐四个领域模块的真实覆盖率报告（行覆盖 80.8%、86.6%、90.9%、72.3%，均过 0.7 门禁），使门禁数值可追溯到 JaCoCo 报告。
- 预防：评审时核对覆盖率报告的实际数值，不把 CI 绿勾等同于质量达标；门禁配置变更纳入 Code Review 范围。

**案例二：文档分支误触发后端作业。**

- 原因：C 的三个 docs/* 文档分支在依赖尚未就绪时触发了后端构建与镜像作业，15 次工作流全部失败，拉低了整体 CI 通过率。
- 解决：在流水线中按路径过滤触发条件（paths-ignore），文档改动不再运行后端编译、测试与镜像构建；后续文档分支不再产生无效后端作业。
- 预防：流水线触发条件按目录分级，文档、工程杂项与代码改动分离；新增作业时同步检查触发路径与依赖关系。
