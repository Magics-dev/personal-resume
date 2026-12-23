# 个人简历网站项目 - 快速上手指南

## 技术栈与版本

### 后端
- **Spring Boot**: 3.2.0
- **Java**: 17
- **MyBatis-Plus**: 3.5.3.1
- **MySQL Connector**: 8.x（由 Spring Boot 管理版本）
- **Spring Security** + **JJWT** 0.12.3（JWT 认证）
- **spring-dotenv** 4.0.0（启动时自动加载 `resume-backend/.env`）
- **H2** 2.2.x（仅本地无 MySQL 时使用的内存库配置）
- **Lombok**: 可选

### 前端
- **Vue**: 3.x（package.json 声明 `^3.3.4`，当前实际安装 3.5.x）
- **Vite**: 4.x（`^4.4.5`，当前 4.5.x）
- **Element Plus**: 2.x（`^2.3.9`，当前 2.13.x）
- **Vue Router**: 4.x、**Pinia** 2.x
- **Axios**: 1.x
- **ECharts**: 6.x（技能雷达/图表）
- **wangEditor 5**（`@wangeditor/editor` + `@wangeditor/editor-for-vue`，后台富文本编辑器）
- **DOMPurify**（前台渲染文章 HTML 前做 XSS 清洗）
- TypeScript 可支持，但当前业务代码均为 JS（`api/index.ts` 是未使用的旧副本，实际入口是 `api/index.js`）

## 目录结构

```
resume-project/
├── resume-backend/                  # 后端项目（Spring Boot）
│   ├── .env                         # 本地环境变量（gitignore，不提交）
│   ├── .env.example                 # 环境变量模板
│   ├── uploads/images/              # 上传的图片（运行时生成，gitignore 可不提交）
│   ├── src/main/
│   │   ├── java/com/resume/
│   │   │   ├── config/              # CorsConfig / MyBatisPlusConfig / WebConfig
│   │   │   ├── controller/          # FrontController / AdminController / UploadController
│   │   │   ├── security/            # SecurityConfig / JwtAuthFilter / JwtUtil / LoginRateLimiter
│   │   │   ├── service/ + impl/     # 业务层（MyBatis-Plus IService）
│   │   │   ├── repository/          # Mapper 接口
│   │   │   └── entity/              # 实体类（UserInfo/Skill/WorkExperience/Project/Education/Article 等）
│   │   └── resources/
│   │       ├── application.yml      # 主配置（MySQL，全部凭据走环境变量）
│   │       └── application-h2.yml   # H2 开发配置（+ schema-h2.sql / data-h2.sql）
│   └── pom.xml
├── resume-frontend/                 # 前端项目（Vue 3 + Vite）
│   ├── src/
│   │   ├── views/front/             # 前台页面（Home/About/Skills/Experience/Projects/Articles/ArticleDetail/Contact）
│   │   ├── views/admin/             # 后台页面（Login/Dashboard/Profile/Skills/Experience/Projects/Education/Articles/ArticleEditor）
│   │   ├── api/index.js             # Axios 实例与前台/后台 API 封装（含 JWT 拦截器）
│   │   ├── router/index.js          # 路由与 requiresAuth 守卫
│   │   ├── utils/index.js           # formatDate / formatDateTime
│   │   └── App.vue                  # 全局响应式基础样式
│   ├── vite.config.js               # 端口 3000，/api 与 /uploads 代理到 8080
│   └── package.json
├── database/schema.sql              # MySQL 建表 + 示例数据脚本
└── claude.md                        # 本文档
```

## 运行命令

### 0. 配置环境变量（必须）
后端不再提供默认口令/密钥，缺少会启动失败。复制模板并填写：
```bash
cd resume-backend
cp .env.example .env
```
`.env` 需包含：`DB_USERNAME`、`DB_PASSWORD`、`ADMIN_USERNAME`、`ADMIN_PASSWORD`、`JWT_SECRET`（≥32 字节随机串）、`MYBATIS_LOG`。
`.env` 已被 `.gitignore` 忽略，**不要提交**。

### 1. 后端启动（MySQL，默认方式）
```bash
cd resume-backend
mvn spring-boot:run
# 或打包运行（更稳，尤其后台/非交互环境）：
mvn -q clean package -DskipTests
java -jar target/resume-backend-0.0.1-SNAPSHOT.jar
```
> `spring-dotenv` 从**当前工作目录**读取 `.env`，必须在 `resume-backend/` 目录下启动，否则读不到环境变量。

### 2. 无 MySQL 时用 H2 内存库（本地快速启动）
```bash
cd resume-backend
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```
H2 使用 `schema-h2.sql` + `data-h2.sql` 自动建表填数；H2 控制台已关闭。

### 3. 前端开发
```bash
cd resume-frontend
npm install
npm run dev      # http://localhost:3000
npm run build    # 生产构建校验
```
访问地址：
- 前台：http://localhost:3000
- 后台登录：http://localhost:3000/admin （`/admin/login` 会重定向到 `/admin`）
- 账号密码见 `resume-backend/.env` 的 `ADMIN_USERNAME` / `ADMIN_PASSWORD`

## 关键配置位置

### 后端配置
- **端口**: `resume-backend/src/main/resources/application.yml`（8080）
- **数据库**: `application.yml` 的 `spring.datasource`（`${DB_USERNAME}` / `${DB_PASSWORD}`，无默认值）
- **管理员账号**: `application.yml` 的 `admin.username`（默认 admin）/ `admin.password`（必须是环境变量 `ADMIN_PASSWORD`）
- **JWT**: `application.yml` 的 `jwt.secret`（必须是环境变量 `JWT_SECRET`，`JwtUtil` 校验 ≥32 字节）/ `jwt.expiration`（24h）
- **CORS**: `com/resume/config/CorsConfig.java`，属性 `cors.allowed-origins`（默认 `http://localhost:3000,http://localhost:3002,http://localhost:5173`，可用环境变量 `CORS_ALLOWED_ORIGINS` 覆盖）
- **安全链**: `com/resume/security/SecurityConfig.java`（公开接口白名单、JWT 过滤器、CSP 等响应头）
- **静态资源映射**: `com/resume/config/WebConfig.java`（`/uploads/**` → `file:uploads/`）
- **上传目录**: `uploads/images/`（相对启动目录）

### 前端配置
- **API 封装**: `resume-frontend/src/api/index.js`（baseURL `/api`；拦截器自动为 `/admin` 请求加 `Authorization: Bearer <token>`，401 时清 token 跳登录）
- **路由**: `resume-frontend/src/router/index.js`（后台路由 `meta.requiresAuth` 校验 `localStorage.adminToken`）
- **Vite 端口/代理**: `resume-frontend/vite.config.js`（3000 → 8080）

## 硬性约束

### 版本兼容性
- **Spring Boot 3.2.0** 必须使用 **MyBatis-Plus 3.5.3.1**（`pom.xml` 固定此版本）
- **Java 17** 必需
- **MySQL 5.7+**；数据库连接凭据见 `.env`（不要写进文档/代码）

### 端口使用
- **后端**: 8080
- **前端**: 3000（Vite dev，代理 `/api`、`/uploads` 到 8080）

### 安全要求（已实现，改代码时必须保持）
- **无默认凭据**：`application.yml` 不提供数据库密码、管理员密码、JWT 密钥默认值；`JwtUtil` 拒绝 <32 字节密钥
- **JWT 鉴权**：`JwtAuthFilter` 拦截所有 `/api/admin/**`（除 `/api/admin/login`），校验失败返回 401；`SecurityConfig` 只把明确的前台接口、`/api/admin/login`、`/uploads/**` 列白名单
- **上传需认证**：`POST /api/admin/upload`（multipart 字段 `file`，仅 jpg/jpeg/png/gif/webp，≤2MB，UUID 重命名，返回 `{ "url": "/uploads/images/..." }`）。前端所有上传（`el-upload` 的 `:headers` 和 wangEditor 的 `customUpload`）都带 `Authorization` 头
- **登录限流**：每 IP 5 次/分钟（`LoginRateLimiter`）；仅当直连来源为本机回环（同机反向代理）时才读 `X-Forwarded-For` 最后一跳，直连请求一律用 `remoteAddr`
- **口令比较**：常量时间比较（`MessageDigest.isEqual`）
- **XSS 防护**：前台 `ArticleDetail.vue` 用 `DOMPurify.sanitize` 后再 `v-html`；CSP 为 `script-src 'self'`（禁止内联脚本）
- **草稿不公开**：前台 `GET /api/articles` 只在后端过滤 `status=published`
- **上传目录**：`uploads/`、`.env`、`.claude/settings.local.json` 不得提交
- **错误信息**：`server.error.include-*` 全部为 never，不泄露堆栈

## API 规范

### 前台 API（`http://localhost:8080/api`，公开）
- `GET /profile` - 个人信息
- `GET /skills` - 技能列表
- `GET /experiences` - 工作经历
- `GET /projects` - 项目列表
- `GET /education` - 教育背景
- `GET /articles` - 已发布文章列表（后端只返回 `published`）
- `POST /articles/{id}/view` - 阅读数 +1（不改 `updated_time`）
- `POST /contact` - 联系表单（当前仅返回成功）
- `GET /uploads/images/{file}` - 上传图片访问

### 后台 API（`http://localhost:8080/api/admin`，除 login 外需 `Authorization: Bearer <token>`）
- `POST /login` - 管理员登录（凭据来自 `.env`），返回 `{ success, token, tokenType }`
- `GET /profile`、`PUT /profile` - 个人信息
- `POST /skills`、`PUT /skills/{id}`、`DELETE /skills/{id}` - 技能
- `POST /experiences`、`PUT /experiences/{id}`、`DELETE /experiences/{id}` - 工作经历
- `POST /projects`、`PUT /projects/{id}`、`DELETE /projects/{id}` - 项目
- `GET /education`、`POST /education`、`PUT /education/{id}`、`DELETE /education/{id}` - 教育
- `GET /articles`、`POST /articles`、`PUT /articles/{id}`、`DELETE /articles/{id}` - 文章（含草稿）
- `POST /upload` - 图片上传（需登录）

## 数据模型（实体字段）

### UserInfo
`id, name, title, avatar, bio, intro, email, phone, github, linkedin, createdTime, updatedTime`

### Skill
`id, categoryId, name, level(0-100), sortOrder, createdTime, updatedTime`
（分类在 `skill_category` 表：`id, name, sortOrder`；前端按 `categoryId` 映射分类名）

### WorkExperience
`id, company, position, startDate, endDate, description, technologies, sortOrder`

### Project
`id, name, description, techStack, demoUrl, githubUrl, imageUrl, sortOrder, createdTime, updatedTime`

### Education
`id, school, major, degree, startDate, endDate, description, sortOrder`

### Article
`id, title, content, summary, coverImage, tags, status(draft|published), isTop, viewCount, sortOrder, createdTime, updatedTime`
- `content` 为 wangEditor 富文本 HTML；早期示例文章可能是 Markdown/纯文本，前台 `ArticleDetail.vue` 通过 `/<[a-z]/` 判断走 HTML 渲染（DOMPurify 清洗）还是纯文本换行显示
- `tags` 为逗号分隔字符串

### SiteConfig（未在前台使用）
`id, configKey, configValue, description, createdTime, updatedTime`

## 前端开发注意事项（已踩过的坑）
1. **弹窗必须 `append-to-body`**：表格/内容卡片带 `backdrop-filter` 和 `overflow-x: auto`，`el-dialog` 不挂到 body 会被父容器裁切、无法相对视口居中。所有后台弹窗都已加 `append-to-body`。
2. **暗色表格不要用 `stripe`**：会变成一黑一白斑马纹。统一透明暗底 + CSS 变量（`--el-table-*`）+ hover 青色高亮；文字色要浅色（不要 `#333`）。
3. **后台增删改**：技能/经历/项目/教育管理均为「表格只读 + 点击编辑弹窗」（添加与编辑复用同一弹窗，`editingId` 区分）；文章管理为独立列表 + 全屏编辑页（`/admin/articles/editor/:id?`）。
4. **Element Plus 响应式**：`el-col` 用 `:xs="24" :sm="12" :md="8" :lg="{ span: 4 }"` + `el-row justify="center"`；不要写 `:offset="0"`，它会覆盖 `:lg-offset` 导致桌面不居中。
5. **移动端**：`clamp()` 流式字号、`aspect-ratio` 图片、表格外层 `overflow-x: auto`、窄屏表单项标签置顶。
6. **H2 与 MySQL 脚本同步**：`schema-h2.sql` 必须与 `database/schema.sql` 字段一致（例如 `user_info.bio` 两处都要有）。
7. **上传 API**：统一 `/api/admin/upload`（需要 JWT），返回 `{ url }` 或 `{ error }`。
8. **axios 拦截器**：仅 `/admin` 开头的 URL 附加 token；401 会清 token 并在非登录页时跳 `/admin`。

## 注意事项
1. **数据库初始化**：MySQL 需先创建 `resume_db` 并执行 `database/schema.sql`（或按 `schema-h2.sql` 建表）
2. **管理员登录**：不要再用旧文档的 `admin/admin123`，以 `.env` 的 `ADMIN_USERNAME`/`ADMIN_PASSWORD` 为准
3. **README/CLAUDE.md 类文件**：不要写入真实密码、密钥
4. **依赖已知问题**：Vite 4 开发服务器有已知漏洞（仅本地开发，勿把 dev server 暴露公网）；wangEditor 已停更（前台已用 DOMPurify 缓解渲染型 XSS）；升级需大版本变更，改前先跑 `npm run build` 与后端 `mvn clean package`
5. **改完安全相关代码**：至少跑一次 `mvn -q clean package -DskipTests`、`npm run build`，并确认无 token 访问 `/api/admin/*` 返回 401
