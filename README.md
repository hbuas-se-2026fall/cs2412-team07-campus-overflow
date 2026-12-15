# CampusOverflow · 校园问答平台（cs2412-team07）

CampusOverflow 是《软件工程》课程贯穿项目：一个按课程组织的校园问答社区，支持注册/登录、提问与回答、
投票、采纳、评论、教师认证、悬赏、声誉/徽章/排行榜、中文全文检索、相关问题、站内通知，以及管理员
校园身份审批与内容软下架。

> 最终验收版本：main HEAD `6192e0bdf41312e5d191f0994b68de37c62dd483`（v1.0-final 标签，PR #13 合并）；验收基线 `24bafe1`（PR #12 合并）。
> 本机正式演示：`http://127.0.0.1:8090`；彩排环境保留在 `http://127.0.0.1:8089`。
> `v1.0-final` 附注标签已创建并指向 6192e0b；发布与回滚命令见 `docs/defense/D7-部署与运维手册.md`。

本仓库是团队最终交付分支，基于教师提供的 27 模块 Spring Boot 3.4 / React 18 骨架完成四个限界上下文：

| 上下文 | 内容 |
| --- | --- |
| Identity | 注册、登录、校园身份认证、课程成员、管理员账号/角色 |
| Q&A | 问题、回答、评论、投票、采纳、教师认证、软删除、问题查询 |
| Reputation | 声誉账本、投票/采纳计分、徽章、悬赏、排行榜、对账 |
| Discovery | 中文全文检索、相关问题、通知与 @ 提及、已读状态 |

## 1. 五分钟启动（Docker Compose）

前置：Docker Desktop、JDK 21、Maven 3.9+、Node.js 20+（仅在本地开发前端时需要）。

```bash
# 1) 在仓库外创建 .env（不要提交真实密码），至少填写以下变量
MYSQL_ROOT_PASSWORD=<root-password>
DB_PASSWORD=<db-password>
CO_FIELD_KEY=<Base64 32 字节>
DEMO_PASSWORD=<演示账号统一密码>
GRAFANA_PASSWORD=<grafana-password>

# 2) 启动完整环境（含 MySQL、Redis、后端、Nginx 前端、Prometheus、Grafana）
docker compose -f deploy/docker-compose.yml --env-file ../.env --profile observability up -d --build

# 3) 访问
#    前端   http://localhost/
#    健康   http://localhost/actuator/health   （经 Nginx 仅代理 health）
#    Grafana http://localhost:3000
#    Prometheus http://localhost:9090
```

隔离验收实例可使用 `deploy/.env.example` 中的端口/容器名覆盖变量；仓库不会写入默认密码或真实密钥。
`docker compose down` 停止容器但保留数据卷；只有明确执行 `down -v` 才会删除数据库。

## 2. 演示账号

`demo` profile 首次启动时由 `DemoDataSeeder` 写入 1 门课程、6 个账号、20 个问题，覆盖提问→回答→
投票→教师认证→采纳→评论→悬赏链路。密码统一取自环境变量 `DEMO_PASSWORD`，不写死在源码或日志中。

| 账号 | 角色 | 用途 |
| --- | --- | --- |
| `2023001` | 学生 A / 小明 | 提问、投票、采纳、编辑自己的问题 |
| `2023002` | 学生 B / 小红 | 回答、收到采纳通知、声誉变化 |
| `2023003` | 学生 C / 小刚 | 评论、投票 |
| `T2001` | 教师 / 王老师 | 教师认证、发起悬赏 |
| `TA3001` | 助教 / 李助教 | 课程管理 |
| `admin01` | 管理员 / 系统管理员 | 身份审批、内容软下架 |

学生自助注册的账号默认 `STUDENT + 未认证`；管理员在“管理台”完成认证后显示认证标记。

## 3. 测试与质量门禁

```bash
# 后端单元测试 + ArchUnit + JaCoCo（覆盖率门槛 0.70）
cd backend
mvn -B test
mvn -B verify -DskipITs

# 端到端集成测试（Testcontainers，需 Docker）
mvn -B verify -Dsurefire.skip=true

# 前端
cd frontend
npm ci
npm run lint
npm run typecheck
npm run build
```

课程验收要求的领域层行覆盖率 ≥ 70% 已在 `backend/pom.xml` 的 `domain.coverage.minimum` 启用；
不要删除测试或降低门槛来获得绿色结果。

## 4. 一键验收脚本

```powershell
# 终端 1：设置演示密码（不要写入文件）
$env:DEMO_PASSWORD = '<demo-password>'

# 核对 20 个问题、5 个标签与三个演示账号
pwsh ./scripts/verify-defense-seed.ps1 -BaseUrl http://127.0.0.1:8089

# 端到端验收：注册 A/B → 提问（标签/代码块/XSS）→ 回答 → 投票 → 采纳
# → 中文搜索 → 声誉/通知 → 越权编辑 403 → 管理员下架 → 排行榜
$env:CO_E2E_PASSWORD = '<e2e-password>'
pwsh ./scripts/defense-e2e.ps1 -BaseUrl http://127.0.0.1:8089 `
  -EvidencePath ../artifacts/runtime/defense-e2e.json
```

脚本只输出通过/失败结果，不打印密码；隔离数据库中的测试数据不会触碰现有演示库。

## 5. 架构与文档

- 模块化单体：`backend/` 下 27 个 Maven 模块，四上下文各自 api/domain/application/infrastructure/interfaces。
- 上下文映射（架构图）：[`docs/ddd/context-map.png`](docs/ddd/context-map.png)。
- 跨上下文只经 `*-api` 或集成事件；发件箱保证最终一致性，消费端幂等。
- 关键决策见 [`docs/adr/`](docs/adr/)；上下文映射、聚合、术语见 [`docs/ddd/`](docs/ddd/)。
- 错误码与 HTTP 映射见 [`docs/错误码.md`](docs/错误码.md)。
- 演示脚本见 [`docs/defense/D6-演示脚本.md`](docs/defense/D6-演示脚本.md)。
- 测试与覆盖率报告见 [`docs/defense/D4-测试报告.md`](docs/defense/D4-测试报告.md)。
- 部署与回滚见 [`docs/defense/D7-部署与运维手册.md`](docs/defense/D7-部署与运维手册.md)。

## 6. 当前版本状态（2026-12-15）

- 功能：四个上下文主链路已实现；管理员网页身份审批与回答软下架入口已补齐。
- 验证：后端单元测试/ArchUnit/覆盖率、前端 lint/typecheck/build、隔离 Compose 端到端测试与
  监控采集的实际结果记录在 `docs/defense/`，以对应证据中的提交 SHA、命令输出与截图为准。
- 未完成的外部条件：课程要求的分支保护截图、真实 Sprint 会议/评审记录、SonarQube 服务端门禁、
  校园网线上域名与个人签字材料需要团队/教师/服务器提供；本地可运行不等于已部署到公网。
- `v1.0-final` 标签已打在 6192e0b；不要移动或覆盖已有标签，验收前不伪造标签。

## 7. 已知限制

- 中文全文检索依赖 MySQL `ngram_token_size=2`，单字关键词会被 `DIS-1001` 拒绝。
- 通知当前为 30 秒轮询 + 页面事件刷新，未使用 SSE。
- 前端使用 npm 锁文件；课程示例中的 pnpm 命令可用 `corepack pnpm` 等价执行，但本仓库 CI 以 npm 为准。
- 生产部署必须通过环境变量注入数据库密码和 `CO_FIELD_KEY`，并启用 HTTPS（`COOKIE_SECURE=true`）。
