# MuseSkin (Peaffee)

护肤电商,前端 Vue 3 + 后端 Spring Boot 3。生产环境部署在腾讯云 `81.70.182.149`,域名 `yuki.sindir.cn`。

## SSH

本机已为生产服务器配置好 SSH 别名,直接用即可:

```
ssh sindir
```

对应 `~/.ssh/config`:
- Host `sindir`
- HostName `81.70.182.149`,User `ubuntu`,IdentityFile `~/.ssh/id_rsa`

> 注意:旧文档里的 `ssh museskin` 别名已废弃,勿再用。

## 部署

线上部署架构、组件清单、实测部署步骤与备份规范详见 **[DEPLOY.md](DEPLOY.md)**。
简况:systemd 服务 `museskin-backend`(jar 在 `/home/ubuntu/MuseSkin/backend/target/`,端口 8082)、静态前端 `/opt/museskin/site`、PostgreSQL 容器 `museskin_postgres`。代码托管在 gitee,但部署走"本地构建 + 上传产物",不走 git。
