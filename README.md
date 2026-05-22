# BookStore - 在线图书商城

一个基于 Spring Boot + Vue 3 的现代化全栈在线图书商城系统。

## 技术栈

### 后端
| 技术 | 说明 |
|------|------|
| Spring Boot 3.4 | MVC 框架 |
| Java 17 | 运行环境 |
| Maven | 项目构建 |
| MyBatis-Plus | ORM 框架 |
| Spring Security | 认证与授权 |
| JWT (jjwt) | 无状态登录令牌 |
| SpringDoc OpenAPI | API 文档 |
| Redis | 缓存（可选） |
| Flyway | 数据库迁移 |
| H2 / MySQL | 数据库（开发/生产） |

### 前端
| 技术 | 说明 |
|------|------|
| Vue 3 | 前端框架 |
| TypeScript | 类型安全 |
| Vite 6 | 构建工具 |
| Vue Router 4 | 路由管理 |
| Pinia | 状态管理 |
| Element Plus | UI 组件库 |
| Axios | HTTP 请求 |
| Sass | 样式预处理 |

### 部署
| 工具 | 说明 |
|------|------|
| Docker Compose | MySQL 8 + Redis 7 容器化 |
| Maven | 后端打包 |

## 项目结构

```
book-store/
├── backend/                     # Spring Boot 后端
│   ├── src/main/java/com/bookstore/
│   │   ├── admin/               # 管理员模块
│   │   ├── book/                # 图书模块
│   │   ├── cart/                # 购物车模块
│   │   ├── category/            # 分类模块
│   │   ├── common/              # 通用组件（异常、结果封装、JWT）
│   │   ├── config/              # 配置（Security、MyBatis、OpenAPI）
│   │   ├── order/               # 订单模块
│   │   ├── payment/             # 支付模块（支付宝 + 微信支付）
│   │   ├── review/              # 评价模块
│   │   └── user/                # 用户与认证模块
│   └── src/main/resources/
│       ├── application.yml       # 主配置
│       ├── application-dev.yml   # 开发环境配置（H2）
│       ├── application-prod.yml  # 生产环境配置（MySQL + Redis）
│       └── db/
│           ├── migration/        # Flyway 迁移脚本
│           ├── dev-schema.sql    # 开发环境建表
│           └── dev-data.sql     # 开发环境初始化数据
├── frontend/                    # Vue 3 前端
│   └── src/
│       ├── api/                 # API 请求层
│       ├── assets/              # 静态资源
│       ├── components/          # 公共组件
│       ├── pages/               # 页面组件
│       │   └── admin/           # 后台管理页面
│       ├── router/              # 路由配置
│       ├── stores/              # Pinia 状态管理
│       └── types/               # TypeScript 类型定义
├── db/                          # 数据库脚本
│   └── seed.sql                 # 示例数据（管理员、分类、图书）
├── docker/
│   └── docker-compose.yml       # MySQL 8 + Redis 7
└── .gitignore
```

## 功能特性

### 用户端
- **用户认证**：注册、登录、JWT 双令牌机制（Access + Refresh Token）
- **图书浏览**：分页展示、热门推荐、关键词搜索
- **分类导航**：多级图书分类（支持二级分类）
- **图书详情**：查看基本信息、价格、库存和用户评价
- **购物车**：添加/删除/修改数量
- **下单结算**：地址管理、订单生成
- **支付集成**：支付宝与微信支付（沙箱模式）
- **订单管理**：查看订单列表与状态
- **图书评价**：已购用户可评分和撰写评价

### 管理员端
- **控制台**：数据概览
- **图书管理**：CRUD 操作
- **订单管理**：查看所有订单、更新状态
- **用户管理**：管理用户状态

### 页面路由

| 路由 | 页面 | 权限 |
|------|------|------|
| `/` | 首页（图书展示） | 公开 |
| `/books/:id` | 图书详情 | 公开 |
| `/category/:id` | 分类浏览 | 公开 |
| `/search` | 搜索结果 | 公开 |
| `/login` | 登录 | 公开 |
| `/register` | 注册 | 公开 |
| `/cart` | 购物车 | 登录 |
| `/checkout` | 结算 | 登录 |
| `/orders` | 订单列表 | 登录 |
| `/payment/:orderNo` | 支付 | 登录 |
| `/admin` | 管理后台 | 管理员 |
| `/admin/books` | 图书管理 | 管理员 |
| `/admin/orders` | 订单管理 | 管理员 |

## 快速开始

### 环境要求
- JDK 17+
- Node.js 18+
- Docker（可选，用于 MySQL + Redis）

### 1. 启动数据库

```bash
cd docker
docker compose up -d
```

### 2. 启动后端

```bash
cd backend
./mvnw spring-boot:run
```

开发模式下默认使用 H2 内存数据库，无需额外配置，启动时自动建表并初始化示例数据。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端运行在 `http://127.0.0.1:3000`，自动代理 API 请求到后端 `8080` 端口。

### 4. 访问

| 地址 | 说明 |
|------|------|
| `http://127.0.0.1:3000` | 前端页面 |
| `http://127.0.0.1:8080/swagger-ui.html` | API 文档 |
| `http://127.0.0.1:8080/h2-console` | H2 数据库控制台（开发模式） |

### 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 普通用户 | _（需注册）_ | _ |

## 配置说明

### 切换生产模式

修改 `application.yml` 中的 `spring.profiles.active` 为 `prod`，并在 `application-prod.yml` 中配置 MySQL 和 Redis 连接信息。

### 支付配置

支付相关配置在 `application.yml` 的 `payment` 节点下：
- **支付宝**：沙箱环境默认指向支付宝沙箱网关
- **微信支付**：需填写商户号、API 密钥等真实或沙箱凭证

> 注意：配置文件中的密钥占位符应替换为实际值，切勿将真实密钥提交到版本控制。

## 开发说明

- 后端遵循 **Controller → Service → Mapper** 三层架构
- 所有 API 统一返回 `Result<T>` 格式：`{ code, message, data }`
- 前端使用 Pinia 管理全局状态（用户认证、购物车）
- 未登录用户访问受保护页面会自动跳转到登录页
- 非管理员访问后台页面会自动跳转到首页

## 许可证

MIT License
