# Peaffee (MuseSkin) — 项目协作与部署规范

本文件是 Peaffee 项目跨电脑、跨 AI Agent 的统一权威规范，随 Git 同步。任何电脑接手或发布本项目前，必须先阅读并严格遵守本文件。

---

## 1. 项目身份（跨电脑唯一指纹）

- **主仓库（GitHub，唯一主源）**：`github.com/sindinyellow/peaffee`
  - 地址：`https://github.com/sindinyellow/peaffee.git`
  - 主分支：`main`
- **镜像仓库（Gitee）**：`gitee.com/sindri-huang/muse-skin`
  - 地址：`git@gitee.com:sindri-huang/muse-skin.git`（优先 SSH 免密）
  - 主分支：`main`
- **严禁以本地路径或目录名区分项目**。
- **技术栈**：
  - 前端：Vue 3 + Vite + Pinia + Vue Router（`src/`，资源在 `public/assets/`）
  - 后端：Spring Boot 3.5 + Java 17 + Maven + Flyway + PostgreSQL（`backend/`）

---

## 2. 多电脑协同与发布铁律（强制门禁）

历史上曾因“本地构建后直接 `scp` 上传、未先提交推送到 Git”，导致线上产物领先仓库、换电脑险些回退线上功能。以下三条为**硬门禁**，任何人员和 AI Agent 均不得违反：

1. **开工前先拉取与核对线上版本**
   - 在任何电脑开始修改代码前，必须先执行：
     ```bash
     git pull origin main
     ```
   - 如涉及部署，先核对线上版本戳（若存在）与本地 `HEAD`：
     ```bash
     ssh sindir "cat /opt/museskin/VERSION 2>/dev/null || echo 'VERSION file not found'"
     git rev-parse --short HEAD
     ```
   - 若线上版本与本地不一致，**必须先停下来查清差异**，严禁直接打包覆盖。

2. **部署前必须先提交并推送到 GitHub（硬门禁）**
   - 在执行任何构建上传或重启线上服务之前，必须同时满足：
     - `git status --porcelain` 输出为空（无未提交改动）
     - 所有本次待部署改动已 `git commit`
     - **`git push origin main` 已成功**（本地 `HEAD` 等于 `origin/main`）
   - 建议同步推送 Gitee 镜像：
     ```bash
     git push gitee main
     ```
   - **严禁**跳过 Git 提交与推送，直接本地构建并 `scp` 覆盖线上。

3. **部署后写入线上版本戳**
   - 每次部署并验证通过后，立即将本次已推送的 commit 短哈希与时间写入服务器 `/opt/museskin/VERSION`：
     ```bash
     SHA=$(git rev-parse --short HEAD)
     ssh sindir "echo \"$SHA $(date '+%Y-%m-%d %H:%M:%S') <frontend|backend|full>\" | sudo tee /opt/museskin/VERSION"
     ```
   - 这样后续在任何电脑部署前都能一眼确认线上跑的是哪个提交。

---

## 3. 线上生产环境信息

- **SSH 别名**：`ssh sindir`（`HostName 43.156.102.2`，`User ubuntu`）
  > 注意：旧文档中的 IP `81.70.182.149` 与旧别名 `ssh museskin` 已废弃，勿再用。
- **绑定域名**：`peaffee.com`
- **后端服务**：
  - `systemd` 单元：`museskin-backend`（端口 `8082`）
  - 运行 JAR：`/home/ubuntu/MuseSkin/backend/target/peaffee-backend-0.1.0.jar`
  - 环境配置：`/home/ubuntu/MuseSkin/.env`
  - 运行日志：`/opt/museskin/backend.log`
- **前端站点**：
  - Nginx 托管静态目录：`/opt/museskin/site`
  - 上传文件目录：`/opt/museskin/uploads`
- **数据库**：
  - PostgreSQL 16 Docker 容器：`museskin_postgres`（线上不使用 `docker-compose.yml`）
- **备份目录**：`/opt/museskin/backups/`

---

## 图片（Cloudflare R2）

- 图片域名只在 `src/config/images.js` 的 `IMAGE_BASE` 配置，须与后端 `.env` 的 `R2_CUSTOM_DOMAIN` 一致；代码里不要再写死图片域名或 `/assets/...` 路径。
- 部署引用新图片的前端**之前**，先运行 `node scripts/sync-images-to-r2.js`，否则页面会缺图。
- 图片缓存一年，换图必须用新文件名。
- 数据库备份只能传到私有桶 `R2_BACKUP_BUCKET`（不绑域名、不开 `r2.dev`），不得放进图片桶。
- 首次切换域名：同步图片 → 迁移历史上传图（`--uploads /opt/museskin/uploads`）→ 部署后端和前端 → 备份数据库后执行 `scripts/migrate-image-urls.sql`。

---

## 4. 标准部署步骤

始终遵循：**先推 Git → 备份旧版 → 构建上传 → 验证 → 写入 `VERSION`**。

### 前端部署
1. 确认已满足第 2 节硬门禁（工作区干净且已推 `origin/main`）。
2. 本地构建：`npm run build`（生成 `dist/`）。
3. 备份线上静态目录：`ssh sindir "cp -a /opt/museskin/site /opt/museskin/site.bak.$(date +%Y%m%d-%H%M%S)"`。
4. 上传 `dist/*` 到 `/opt/museskin/site/`，并确保目录权限可被 Nginx 读取。
5. 访问 `https://peaffee.com` 校验首页及核心接口正常。
6. 写入 `/opt/museskin/VERSION`（标记 `frontend`）。

### 后端部署
1. 确认已满足第 2 节硬门禁（工作区干净且已推 `origin/main`）。
2. 本地打包：`mvn -f backend/pom.xml clean package -DskipTests`。
3. 备份线上数据库/旧 JAR 到 `/opt/museskin/backups/`：
   ```bash
   ssh sindir "cp /home/ubuntu/MuseSkin/backend/target/peaffee-backend-0.1.0.jar /opt/museskin/backups/peaffee-backend-0.1.0.jar.bak.$(date +%Y%m%d-%H%M%S)"
   ```
4. 上传新 JAR 替换 `/home/ubuntu/MuseSkin/backend/target/peaffee-backend-0.1.0.jar`。
5. 重启服务并检查状态与日志：
   ```bash
   ssh sindir "sudo systemctl restart museskin-backend && sleep 5 && systemctl status museskin-backend --no-pager && tail -n 50 /opt/museskin/backend.log"
   ```
6. 写入 `/opt/museskin/VERSION`（标记 `backend`）。

---

## 5. 关键避坑清单

1. **Flyway 迁移脚本（`backend/src/main/resources/db/migration/V*.sql`）**
   - 当前线上已执行至 **`V7`**（含支付库存预留、配送标记和 PayPal 快捷结账）。
   - **严禁修改**任何已上线的历史迁移文件；数据库变更必须新增 `V8__*.sql` 及以上版本。
   - 必须保持 **LF 换行**（已由根目录 `.gitattributes` 锁定），防止 Windows `core.autocrlf=true` 改变 Flyway 校验和导致后端启动失败。
2. **线上 `.env` 文件**
   - `/home/ubuntu/MuseSkin/.env` 仅保存在服务器，**严禁覆盖或提交到 Git**。
3. **勿直接使用 `package.json` 中的旧 `npm run deploy`**
   - 该脚本仍引用已废弃的 `museskin` SSH 别名，且不包含 Git 推送门禁与备份步骤。
4. **PayPal 支付确认**
   - 扣款时请求完整明细并使用稳定的幂等键。遇到超时、已扣款或明细不全时，只查询已绑定的 PayPal 订单。刷新页面和重复回调不得触发二次扣款。
   - 仅凭订单级 `COMPLETED` 不得确认付款。核实扣款已完成、交易归属、交易号、实付金额和币种后才能记账。查询和已验签的回调共用幂等确认流程。
   - 结果不明时保留库存预留并提示顾客勿重复付款。明确拒付或人工核查后取消订单才能释放预留。自动化回归测试使用隔离数据库和模拟支付响应。
5. **PayPal 快捷结账与配送**
   - 先显示付款入口。打开或取消 PayPal 仅产生短期结账记录，不建正式订单、不占库存、不发邮件。授权返回后由买家确认通知邮箱和金额，只有明确确认付款才发起扣款。SDK 的 `commit=false` 与订单的 `CONTINUE` 保持一致。
   - 服务端按商品的配送属性判定整单，新商品默认需配送。仅无需发货的商品可跳过收货信息，混有实物必须配送。手填地址要传给 PayPal，快捷支付以 PayPal 确认的收货信息为准，不用银行卡账单地址代替。地址缺项时仅补缺项，变更需重新确认。
   - 快捷结账使用私有、限时且绑定当前用户与 PayPal 订单的凭据。核对授权状态、订单归属、商品、金额、币种与收货信息后才建单。浏览器付款恢复记录不保存联系信息、地址或结账凭据。
