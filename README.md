# 智维云 · 设备巡检维保平台

前后端分离的设备运维管理系统，覆盖设备台账、扫码巡检、异常转工单、七态工单流转、SLA 时限、备件库存与运营报表。

- 前端：Vue 3 + Vite + ECharts
- 后端：Spring Boot 3 + MyBatis-Plus + MySQL + Redis + JWT + SSE
- 设计：暖白 + 炭黑 + 低饱和暖金，黑白简约高级风

![工作台](screenshots/dashboard.png)

## 功能

- **工作台**：设备总数、待处理工单、巡检完成率、SLA 超时 KPI；工单趋势、状态分布、设备健康度、待办告警、最近工单
- **设备台账**：搜索筛选、健康度、状态、二维码入口
- **工单中心**：七态看板 / 列表、SLA 倒计时、优先级与负责人、状态流转轨迹
- **巡检管理**：巡检计划进度、今日任务
- **备件库存**：安全库存水位、低库存预警、领用扣减
- **报表分析**：车间工单量、SLA 达标率趋势、效率排行
- **系统设置**：组织、角色、通知与系统参数

## 目录结构

```
.
├── src/                 # Vue 前端
├── server/              # Spring Boot 后端
│   ├── db/              # schema.sql / data.sql
│   └── src/main/java/com/zhiwei/
├── screenshots/         # 页面截图
├── LICENSE
└── README.md
```

## 快速开始

### 1. 前端

```bash
npm install
npm run dev
```

打开 http://127.0.0.1:5173/  
Vite 已配置 `/api` 代理到 `http://localhost:8080`。

### 2. 数据库

```bash
mysql -uroot -p < server/db/schema.sql
mysql -uroot -p < server/db/data.sql
```

数据库名 `zhiwei`，首次启动自动创建管理员 `admin / 123456`。

### 3. 后端

```bash
cd server
mvn spring-boot:run
```

或在 IDEA 中打开 `server/pom.xml`，JDK 17，配置 `DB_PASSWORD` 环境变量后运行 `ZhiweiApplication`。

- 服务：http://localhost:8080
- Swagger：http://localhost:8080/swagger-ui.html
- 健康检查：http://localhost:8080/api/health

接口文档启动后访问 `/doc.html`（Knife4j）。

## Docker 一键部署

前端、后端、MySQL、Redis 全部容器化，Nginx 托管前端并反向代理 `/api`。

> Docker 构建阶段会自动执行 `npm ci && npm run build`，把 `dist` 复制到 Nginx 的 `/usr/share/nginx/html`；运行时只有 Nginx，不需要在宿主机执行 `npm run dev`。

```bash
cp .env.example .env
# 编辑 .env，设置 MySQL/Redis 密码和至少 32 字节的 JWT_SECRET
docker compose up -d --build
```

启动后：

- 前端：http://localhost:80
- Knife4j 文档：http://localhost/doc.html
- Swagger：http://localhost/swagger-ui.html
- 查看状态：`docker compose ps`
- 查看后端日志：`docker compose logs -f server`

首次启动 MySQL 会自动执行 `server/db/schema.sql` 和 `data.sql`。  
需要重置数据库时：

```bash
docker compose down -v
docker compose up -d --build
```

> `.env` 已在 `.gitignore` 中，不会提交到 GitHub。  
> 如果本机 80 端口被占用，改 `.env` 里的 `FRONTEND_PORT`。

## 说明

- Redis 用于看板缓存，未启动 Redis 时接口自动降级查库
- 前端已接入后端 API；后端不可用时页面自动回退到 mock 数据，方便单独预览
- 生产环境请更换 `JWT_SECRET`，并使用 HTTPS

## License

MIT
