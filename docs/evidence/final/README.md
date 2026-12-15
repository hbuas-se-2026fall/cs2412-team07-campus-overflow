# 最终发布验收证据（main@24bafe1）

| 文件 | 内容 |
| --- | --- |
| `seed-main.json` | 正式库 `co-final-20261215` 干净种子：20 问题、23 标签、三角色登录 PASS，`2024180111` 未注册 |
| `e2e-main.json` | main@8090 的一键 E2E 11/11 PASS |
| `offline-check.json` | 浏览器阻断所有非 localhost 请求后的登录/列表/详情 PASS；外部 `example.com` 被阻断 |
| `offline-local-demo.png` | 断网模拟下的页面截图 |
| `flyway-main.txt` | 正式库 6 个 Flyway 迁移全部 success |
| `ci-main.json` | main Actions run 49528230011 的后端/前端结果；镜像结果按实际 job 结论为准 |

## 边界说明

- 断网是“浏览器级网络隔离 + 仅 localhost 依赖”验证，不是物理拔网。答辩电脑仍需现场拔网复核。
- E2E 后正式库已 `down -v` 重建，当前为 20 问题、`2024180111` 0 条；8089 彩排库未删除。
- main CI 的镜像 Job 与本地 `docker compose build` 是两套证据，不互相替代。
