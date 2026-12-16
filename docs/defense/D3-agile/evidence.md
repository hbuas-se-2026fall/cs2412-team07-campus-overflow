# D3 敏捷过程证据包（模板 C：C1–C4）

> 校园问答平台 CampusOverflow · 团队 07 · 2026 年 12 月
> 本目录是模板 C 规定的分件材料；同一内容的排版稿见《D3-敏捷过程证据包（模板C）.docx》。

## 四、证据要求与索引（C4）

模板对证据提出三项要求：PR 用 Closes #编号 关联 Issue、看板截图带日期、会议记录当天入库。团队执行情况与偏差如下，偏差部分给出替代追溯方式，便于评委按提交 SHA 直接核验。

### （一）三项要求的执行情况

**表 20　模板 C 证据要求执行情况**

| 要求 | 执行情况 | 替代追溯方式 / 待补事项 |
| --- | --- | --- |
| PR 用 Closes #编号 关联 Issue | 未执行：团队全程未启用 GitHub Issues（Issue 数 0），PR 描述改以“对应用户故事编号 + 验证命令 + 未完成项”三段式书写 | 以 PBI 编号（US-0xx）→ PR 编号 → 提交 SHA 三段追溯；C1 表“Issue”列即 PR 编号，可在 Pull requests 页核对 |
| 看板截图带日期，每 Sprint 至少一次 | 未执行：仓库未启用 GitHub Projects 看板，Sprint 增量以 sprint-backlog.md 与 PR 列表为准 | sprint-backlog.md 按 S0–S4 列出任务、负责人、状态与证据链接；看板截图由 PO 在取得仓库权限后补 |
| 会议记录当天提交仓库 | 部分执行：站会为项目群文字形式，未逐日入库；Sprint 计划/评审/回顾的结论写入了本包 | 本包提交进 docs/defense/D3-agile/；原始群聊由 SM 导出后作为附件随包提交 |

### （二）本包证据索引

**表 21　证据索引**

| 证据 | 位置 | 核验方式 |
| --- | --- | --- |
| 产品待办列表与优先级 | 本包 C1；docs/backlog/product-backlog.md | 对照 13 条故事的 ID、点数与优先级 |
| 验收标准（GWT） | docs/backlog/stories/*.feature（9 份） | 逐条对照 C1 的验收标准列 |
| Sprint 待办与完成情况 | 本包 C2；docs/backlog/sprint-backlog.md | 对照 PR 合并时间与提交 SHA |
| 提交分布与贡献统计 | git log / git shortlog | git shortlog -sne --no-merges main |
| PR 与评审记录 | GitHub Pull requests（#1–#19、#9–#13） | gh pr list --state all |
| 测试与覆盖率数据 | docs/defense/D4-测试报告.md；D4-coverage/ | mvn test；JaCoCo 四域报告 |
| CI 运行记录 | .github/workflows/ci.yml；Actions 35 次运行 | 按 run 编号核对成功/失败 |
| 版本冻结 | 标签 v1.0-final（6192e0b） | git show v1.0-final |

### （三）可复核命令

在仓库根目录执行以下命令，即可复现本包中的统计值（时间口径为 2026-12-16，main @ 6192e0b）：

```bash
git log --no-merges --date=short --pretty=format:'%ad %an %s' main
git shortlog -sne --no-merges main
git log --merges --date=short --pretty=format:'%ad %s' main
git show --stat v1.0-final
```

### （四）已知偏差与整改承诺

- Issue 与看板缺失：属于过程工具未启用的缺陷，不是记录事后补写。整改方式为在下一版本启用 Issues 与 Projects，并在 Sprint 计划会当日同步建 Issue，PR 描述统一写 Closes #编号。
- Sprint 3 中段产出稀疏：燃尽图未美化，保留实际形状；回顾会已把“连续 3 天无提交即升级”列为行动项。
- 会议记录未逐日入库：本包的站会表是依据提交与 PR 活动整理的，日期可核验，逐字记录以群聊导出为准。
- 本包不含任何虚构的 Issue 编号、测试通过率或覆盖率数字；所有数值均可在仓库或 Actions 记录中查到出处。
