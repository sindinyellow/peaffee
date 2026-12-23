# Peaffee (MuseSkin)

> **权威规范**：完整协作规范、多电脑发布铁律（**部署前必须先提交并推送到 GitHub**）、线上组件清单与避坑事项统一以 **[AGENTS.md](AGENTS.md)** 为准。

护肤 / 晶石护理电商，前端 Vue 3 + 后端 Spring Boot 3.5。生产环境部署在 `43.156.102.2`，域名 `peaffee.com`、`yuki.sindir.cn`。

## SSH

使用已配置的 SSH 别名：

```bash
ssh sindir
```

- Host `sindir`：`HostName 43.156.102.2`，`User ubuntu`
- 注意：旧 IP `81.70.182.149` 与旧别名 `ssh museskin` 已废弃，勿再用。

## 仓库与部署

- 主仓库（GitHub）：`https://github.com/sindinyellow/peaffee.git`（`origin`，`main` 分支）
- 镜像仓库（Gitee）：`git@gitee.com:sindri-huang/muse-skin.git`（`gitee`，`main` 分支）
- **部署铁律**：每次部署前必须先完成 `git commit` 并 **`git push origin main`**，部署后将 commit 短哈希写入线上 `/opt/museskin/VERSION`。
- 线上简况：`systemd` 服务 `museskin-backend`（JAR 在 `/home/ubuntu/MuseSkin/backend/target/peaffee-backend-0.1.0.jar`，端口 `8082`）、Nginx 静态前端 `/opt/museskin/site`、PostgreSQL 16 Docker 容器 `museskin_postgres`。详见 **[AGENTS.md](AGENTS.md)**。

