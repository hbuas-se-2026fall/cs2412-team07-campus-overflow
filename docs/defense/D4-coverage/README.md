# D4 · 覆盖率 HTML 报告归档

本目录归档后端四个领域模块的 JaCoCo 覆盖率 HTML 报告，由本机在 `backend/` 目录执行：

```bash
mvn -B verify -DskipITs
```

生成（JaCoCo 0.8.12，绑定 verify 阶段）。各子目录对应模块，打开其中的 `index.html` 即可查看行覆盖、分支覆盖与逐类明细。

| 子目录 | 对应领域模块 | 主要内容 |
| --- | --- | --- |
| `identity/` | co-identity-domain | 身份与会话领域模型、审批规则 |
| `qa/` | co-qa-domain | 提问、回答、投票、评论领域模型 |
| `reputation/` | co-reputation-domain | 声誉账户、只追加流水、悬赏规则 |
| `discovery/` | co-discovery-domain | 搜索、通知领域模型 |

## 覆盖率门禁

后端父 POM 中 `domain.coverage.minimum` 为 `0.70`（行覆盖率门禁），四个领域模块均通过检查；具体行/分支覆盖率以各模块 HTML 报告为准，测试统计汇总见上级目录 `D4-测试报告.md`。

## 重新生成

在仓库根目录进入后端后重新执行上面的 Maven 命令，产物位于各模块 `target/site/jacoco/`，再按需拷贝回本目录。
