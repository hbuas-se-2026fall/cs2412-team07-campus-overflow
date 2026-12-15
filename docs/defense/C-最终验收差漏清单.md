# C · 最终验收差漏清单（2026-12-15）

> 对照材料：
> - 《CampusOverflow 实验部分》Lab1～Lab8，PDF 页 1–15（正文页 48–62）。
> - 《CampusOverflow 实验指导书 V3》第 6、8、9 章与附录（PDF 页 28–61）。
> - 《CampusOverflow 团队项目答辩资料模板》D1–D9 与模板 F 检查清单。
>
> 状态只用五种：**当前版本已实测 / 仅有历史证据 / 缺功能 / 缺证据 / 需外部条件**。
> “已实现”“已实测”“已合入”“已部署”不互相替代；本表以当前工作树 + 隔离 Compose 实测为准，
> 候选提交 SHA 见最终回复与最终 PR。

## A. 仓库、PR、标签与流水线

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| 正式仓库、origin、main（V3 7.1，PDF 41–45） | `origin=https://github.com/hbuas-se-2026fall/cs2412-team07-campus-overflow`；main `9a6e95d`；PR #10 已合并 | 当前版本已实测 | 无 | 保持 main 不直推 |
| PR #2/#6/#11（历史交付/预验收） | #2 `docs(c): 更新最终集成核验...`、#6 `补齐交付图表...`、#11 `记录三方集成预验收...`，均 OPEN | 仅有历史证据 | 未合并、基线旧；部分内容已被本轮覆盖 | 不重复开同类 PR；在最终 PR 说明复用/替代关系，必要时关闭 |
| 部署 Draft #12（V3 8.4） | #12 已 **Ready for review**，head `caa5f44`，8 commits；内容含非 root 镜像、监控、隔离 Compose 与最终验收 | 当前版本已实测 | 未合并；Dockerfile jar 路径与 web healthcheck 曾缺陷，已修复并通过 CI | 由团队按评审流程合并；不自动合并 |
| v1.0-final 标签（模板 D7；V3 9.4） | `git ls-remote --tags` 无标签 | 缺证据 | 无标签；候选代码 `31c7cf3`，PR 验证 head `caa5f44` | 合并 main 且 CI 绿后由团队打标；不移动/伪造标签 |
| 最新 Actions（V3 8.1/9.1） | PR #12 run [49522366995](https://github.com/hbuas-se-2026fall/cs2412-team07-campus-overflow/actions/runs/49522366995)：后端/前端 success，镜像 skipped（PR） | 当前版本已实测 | 镜像 Job 只在 push main 构建；main 尚未合入 | 合并后确认 images/smoke；最终以新 main run 为准 |

## B. Lab1 团队组建与协作工具链（PDF 页 1–3 / 正文 48–50）

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| 仓库 URL + 分支保护 | 仓库存在；PR/提交可查 | 需外部条件 | 本机无仓库 Settings 权限/截图；无法证明保护规则与 bypass | PO/管理员在 GitHub Settings→Rules 截图（main/develop：PR、≥1/≥2 approve、CI、禁强推、禁 bypass） |
| 看板 ≥5 初始 Backlog | `docs/backlog/product-backlog.md` 有故事表 | 缺证据 | 无真实 Projects 看板截图 | PO 提供看板 URL/带日期截图；不要把 Markdown 表当看板 |
| 团队章程 v1.0 + 全员签字 | `docs/team/team-charter-v1-draft.md` 仍为草案 | 缺证据 | 未形成 `charter-v1.0.md`，无签字/确认 | 全员确认后定稿；签字或 commit message 签名按课程要求 |
| 每人 hello/角色承诺 + 首次 PR 合并 | A/C 的 hello、role-commit 文件存在；PR #2/#6/#11 未合并 | 仅有历史证据 | B 文档/首次 PR 证据不全；C 承诺未确认 | B 补 hello/role-commit 与 PR；C 本人确认 role-commit |
| IM 群、首次站会 | 未见可引用证据 | 需外部条件 | 无法从仓库证明 | 团队提供群/会议记录；不补造 |

## C. Lab2 需求建模工作坊（PDF 页 3–4 / 正文 50–51）

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| 用户故事地图 PNG/PDF | `docs/backlog/user-story-map.md`；本轮生成 `user-story-map.png` | 当前版本已实测 | 无真实访谈记录/现场照片 | 保留 PNG；访谈记录由 A 提供，不能用生成图代替 |
| Product Backlog（ID/优先级/SP） | `docs/backlog/product-backlog.md` | 当前版本已实测 | 表格列与课程模板不完全一致（INVEST 列等） | 按模板补列；保留原文件 |
| ≥8 条 Gherkin（正常/边界/异常） | `docs/backlog/stories/` 9 个 `.feature` | 当前版本已实测 | 未接 Cucumber 执行；场景是文档级 | 答辩前说明“场景已写、以 JUnit/HTTP/UI 实测对应”；如需 Cucumber 再接入 |
| Sprint 1 Backlog 截图、任务到人 | `docs/backlog/sprint-backlog.md` 文字版 | 缺证据 | 无真实看板截图 | PO 提供看板截图；文字版不能冒充 |

## D. Lab3 DDD 事件风暴（PDF 页 4–6 / 正文 51–53）

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| 事件风暴现场照片/数字白板 | `docs/ddd/event-storm.md` 文字记录 | 缺证据 | 无现场照片/白板截图 | 团队提供真实照片；不能用文字记录冒充 |
| Context Map PNG | `docs/ddd/context-map.md`；本轮生成 `context-map.png` | 当前版本已实测 | 图由文档生成，不是会议照片 | 保留；讲解时说明来源 |
| 聚合清单/不变式 | `docs/ddd/aggregate-list.md`、`qa-aggregate.md` | 当前版本已实测 | 与最终代码的字段/约束需逐项核对 | 答辩前用代码复核；差异写入 ADR/说明 |
| 统一语言 ≥30 术语 | `docs/ddd/ubiquitous-language.md` 本轮扩到 50+ 条 | 当前版本已实测 | 需全员认同记录 | 团队确认；术语与代码一致 |

## E. Lab4 后端工程骨架与领域代码（PDF 页 6–8 / 正文 53–55）

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| 27 模块 Maven 工程、`mvn clean install` 全绿 | 27 模块 `mvn test`/`verify -DskipITs` 在 Linux 容器成功；本轮修复 Identity 误放代码 | 当前版本已实测 | 未记录 `clean install` 原样命令；本机 Windows Mockito 限制 | 在 Linux/CI 执行 `mvn clean install -DskipTests` 留日志；不要把 test 写成 install |
| application.yml 启动 + DB | 隔离 Compose 后端 healthy；Flyway 6 迁移成功；种子 20 问题 | 当前版本已实测 | 无 | 保留启动日志/health |
| 课程命名 ADR-002-package-structure | 现有 `docs/adr/001-模块化单体.md` 等真实 ADR | 仅有历史证据 | 文件名/编号与课程模板不同，内容等价但未映射 | 增加索引说明“001 等价 ADR-002”，不伪造历史文件 |
| Postman Collection `POST /api/v1/questions` | 无 Collection；有 HTTP E2E 脚本 | 缺证据 | 无 Postman 导出 | 从 E2E 脚本生成 Collection 或用 Swagger 截图；不要声称已验证 Postman |

## F. Lab5 前端工程与对接（PDF 页 8–10 / 正文 55–57）

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| `pnpm dev` 首页可访问 | Vite 开发服务 5173 实际启动；生产 Nginx 8089 首页 200 | 当前版本已实测 | 实际使用 npm，不是 pnpm | 说明技术差异；如需严格 pnpm，用 corepack 复跑 |
| `pnpm lint`/`typecheck` 全绿 | `npm run lint`、`npm run typecheck` 0 error；`npm run build` 成功 | 当前版本已实测 | 命令是 npm，不是 pnpm | 答辩时如实说明；不以 pnpm 名义写结果 |
| pre-commit 拦截 | `.husky/pre-commit` 执行 lint+typecheck；本轮本机执行通过 | 当前版本已实测 | 未提交一次不合规样例验证“拦截” | 可选：临时制造 lint 错误验证 hook 后恢复；不要提交坏代码 |
| 提问→列表→详情 E2E 30 秒录屏 | 本轮 UI 录制 52 秒，含更多链路 | 当前版本已实测 | 超过 30 秒；独立 30 秒片段未剪 | 从录屏裁 29 秒提问→详情片段，或现场演示 |

## G. Lab6 核心特性与 Sprint Review（PDF 页 10–11 / 正文 57–58）

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| Sprint 3 增量在 main 可演示 | 当前分支基于 main + 部署/最终验收；功能在隔离环境实测 | 当前版本已实测 | 尚未合入 main；PR 待建/更新 | 最终 PR 合入后复跑并更新证据 |
| Sprint Review 演示视频/现场录屏 | 本轮录屏 `C:\Users\思源\Desktop\CampusOverflow答辩备用录屏.mp4`（52 秒） | 当前版本已实测 | 不是 Sprint Review 会议录像；无讲解音频 | 答辩前现场彩排；会议录像需团队实际举行后提供 |
| `docs/retro/sprint-3.md` 回顾纪要 | 未见真实回顾纪要 | 缺证据 | 不能补造会议 | SM/PO 在真实回顾后提交；C 可整理模板 |
| 本 Sprint 关键 ADR | `docs/adr/001–008` 真实存在；本轮新增 `009-最终验收环境与镜像修复.md` | 当前版本已实测 | 无 | 答辩时讲清 009 的取舍；不冒充历史 ADR |

## H. Lab7 测试、评审与质量门禁（PDF 页 11–13 / 正文 58–60）

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| 单元测试覆盖率 >70%、核心聚合 90%+ | 四域 80.79/86.64/72.29/90.91%；门禁 `All coverage checks have been met` | 当前版本已实测 | 核心聚合单独 90% 未逐类统计 | 从 JaCoCo 按类导出核心聚合；不足则补测 |
| ≥1 契约测试 + 1 E2E | HTTP E2E、UI E2E；CI 后端 job 已跑 `CampusOverflowFlowIT`（Testcontainers） | 当前版本已实测 | 契约测试未单列 | CI 已覆盖 E2E；补 1 条契约测试或说明 API 契约测试落点 |
| SonarQube + Checkstyle CI 门禁 | 未见 SonarQube 实例/Dashboard；无 Checkstyle 配置 | 需外部条件 | 缺服务端与令牌；当前 CI 未接 | 团队/教师提供 SonarQube；本地可先加 Checkstyle，不伪造 Dashboard |
| ≥4 份高质量 PR 评审 + 清单 | 历史 PR 有评审记录但未本轮核对 4 份；无 `review-checklist.md` | 缺证据 | 评审数量/实质意见未证明 | 每人选非本人 PR 深评 ≥5 条；C 整理清单；截图/链接归档 |

## I. Lab8 CI/CD、容器化与上线（PDF 页 13–15 / 正文 60–62）

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| 可访问线上 URL | 仅本机 `http://127.0.0.1:8089` | 需外部条件 | 无校园网/公网域名、无服务器 | 教师/运维提供域名+部署权限；本地地址不得写成线上 |
| CI/CD build/test/镜像/部署/Smoke | CI 有 backend/frontend/images；无 registry push、SSH 部署 Job | 仅有历史证据 | 缺自动部署与 smoke；镜像 Job 只在 push main | 在最终 PR 补 deploy job（需 Secrets/服务器）；无权限则明确外部依赖 |
| Docker 多阶段、非 root、compose 健康检查 | 后端/前端镜像构建；非 root；6 服务 Compose；本轮修复 jar 路径与 web healthcheck | 当前版本已实测 | 旧 compose 未含自动部署；镜像未推 registry | 保留实测日志；registry/部署需外部 |
| Grafana 5 指标 + ≥1 告警 | Prometheus target up；3 条规则 loaded；Grafana Dashboard 5 面板；`co_outbox_*` 有值 | 当前版本已实测 | 无长期真实流量；告警未实际触发 | 现场制造 5xx/延迟演示告警，或说明规则已加载未触发 |
| 运维手册 v1.0 | `docs/defense/D7-部署与运维手册.md` | 当前版本已实测 | 缺真实回滚演练记录 | 按手册做一次回滚演练并记录时间/结果 |

## J. V3 指导书与答辩模板横切项

| 要求/页码 | 现有证据 | 状态 | 差漏 | 补齐动作 |
| --- | --- | --- | --- | --- |
| 8.3 覆盖率门禁（PDF 51–52） | `domain.coverage.minimum=0.70`；四域通过 | 当前版本已实测 | 无 | 保持 |
| 8.1 五阶段 CI + 前端（PDF 50） | `.github/workflows/ci.yml`；main 最新 run success | 当前版本已实测 | 新提交未跑；IT 在 Windows 本机受限 | 推送后看新 run；CI Linux 为权威 |
| 9.1 分支保护/评审/Issue/看板（PDF 54–55） | 仓库/PR 历史 | 需外部条件 | 保护规则、看板、Issue 关闭证据需 GitHub 权限 | PO/管理员提供截图与链接 |
| 9.4 最终交付（PDF 55） | 源码/ADR/DDD/测试报告/演示脚本/录屏 | 当前版本已实测 | D1 PPT、D2 总结 PDF、D3 过程包、D5 Git 报告、D8 签字、D9 互评未完成 | 按模板生成/收集；D8 本人签名，D9 答辩后提交 |
| 模板 F 演示前检查（模板页 1） | D6 脚本；20 问题/23 标签；三角色登录；125%/390px；离线 Compose | 当前版本已实测 | 需在答辩电脑再跑一次；备用录屏 52 秒 | 现场按 D6 彩排；保留旧演示服务/卷/VHDX |
| D1 12–16 页 PPT | 无 | 缺证据 | 未制作 | 按模板 A 制作；C 提供测试/部署/演示页素材 |
| D2 总结报告 15–30 页 | 无 | 缺证据 | 未制作 | 按模板 B 汇总；引用本轮证据 |
| D3 敏捷过程包 | 有 backlog/Sprint 文字，缺燃尽图/会议记录 | 缺证据 | 无真实 Sprint 记录 | PO/SM 提供；不补造 |
| D5 Git 协作报告 | 无独立报告 | 缺证据 | 未统计贡献/评审 | 从 `git shortlog`/PR 数据生成，注明统计口径 |
| D8 个人声明 | `docs/defense/D8-individual/...md` 草稿 | 缺证据 | 未签名 | 本人核对后签名/日期 |
| D9 同伴互评 | 无 | 需外部条件 | 答辩后 24h 内独立提交 | 组员本人提交，C 不代填 |

## K. 本轮已关闭的差漏（避免重复修）

| 差漏 | 处置 | 证据 |
| --- | --- | --- |
| 管理员只有接口、无网页入口 | 新增 `/admin` 身份审批 + 详情页“下架回答” | UI 12/12 PASS；01/05 截图 |
| 下架回答可能误删已采纳回答 | UI 隐藏已采纳回答按钮；E2E 断言保留 | `defense-e2e.ps1`、UI result |
| 注册失败提示笼统 | 前端字段提示 + 后端 `@Pattern/@Email` | `registration-checks.json`：409/422/400 字段错误 |
| Identity 模块误放重复 Reputation 骨架 | 删除 4 类 + 1 测试；Identity domain 14/14 | Linux Maven test |
| 后端镜像 jar 名不匹配 | Dockerfile 改为 `campus-overflow.jar` | 镜像重建、backend healthy |
| 前端 healthcheck 用 localhost 失败 | 改为 `127.0.0.1` | web healthy |
| 容器内 Maven Central 403 | `deploy/maven-settings.xml` 镜像 | 镜像构建成功 |
| 注册表/页面无 20 问题 | DemoDataSeeder 20 问题；23 标签 | `verify-defense-seed.ps1` PASS |
