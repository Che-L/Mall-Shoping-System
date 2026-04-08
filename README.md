# Mall-Demo 架构篇

基于 **Spring Boot 3** 的商城后端演示项目，涵盖架构篇全部核心整合内容：**MyBatis**、**Swagger**、**Redis**、**Spring Security + JWT**、**Elasticsearch**、**MongoDB**、**RabbitMQ**、**MinIO**，风格与 [macrozheng/mall-learning](https://github.com/macrozheng/mall-learning) 中的 mall-tiny 一脉相承。

---

## 目录

- [技术栈](#技术栈)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [架构篇模块](#架构篇模块)
  - [整合 MyBatis](#整合-mybatis)
  - [整合 Swagger](#整合-swagger)
  - [整合 Redis](#整合-redis)
  - [整合 Spring Security](#整合-spring-security)
  - [整合 Elasticsearch](#整合-elasticsearch)
  - [整合 MongoDB](#整合-mongodb)
  - [整合 RabbitMQ](#整合-rabbitmq)
  - [整合 MinIO](#整合-minio)
- [主要 API 一览](#主要-api-一览)
- [认证与权限](#认证与权限)
- [代码生成](#代码生成mybatis-generator)
- [包结构](#包结构)

---

## 技术栈

| 类别 | 技术 / 版本 |
|------|------------|
| 运行时 | Java 17 |
| 框架 | Spring Boot 3.3.5（Web、AOP、Actuator、Security） |
| 持久层 | MyBatis 3.0.3、PageHelper、Druid |
| 缓存 | Spring Data Redis（Lettuce） |
| 搜索 | Elasticsearch（Spring Data Elasticsearch） |
| 文档存储 | MongoDB（Spring Data MongoDB） |
| 消息队列 | RabbitMQ（Spring AMQP） |
| 对象存储 | MinIO |
| 安全 | Spring Security、JJWT（HS512） |
| 接口文档 | SpringDoc OpenAPI 3（Swagger UI） |
| 工具 | Lombok、Hutool |

---

## 环境要求

| 依赖 | 版本要求 |
|------|---------|
| JDK | 17+ |
| Maven | 3.6+ |
| MySQL | 8.x（默认库名 `mall_tiny`） |
| Redis | 任意稳定版，默认本机 `6379` |
| Elasticsearch | 与 Spring Data Elasticsearch 版本匹配 |
| MongoDB | 任意稳定版，默认本机 `27017` |
| RabbitMQ | 任意稳定版，默认本机 `5672` |
| MinIO | 任意稳定版，默认本机 `9000` |

> 仓库内未附带 SQL 脚本，需自行创建数据库并导入与 **mall-tiny** 兼容的表结构。

---

## 快速开始

**1. 创建数据库并配置连接（见下方配置说明）。**

**2. 依次启动中间件：**

```bash
# Redis
redis-server

# Elasticsearch
./bin/elasticsearch

# MongoDB
mongod --dbpath /data/db

# RabbitMQ
rabbitmq-server

# MinIO
minio server /data/minio
```

**3. 启动项目：**

```bash
mvn spring-boot:run
```

或在 IDE 中运行主类 `com.MallApplication`。

**4. 服务默认地址：** `http://localhost:8080`

**5. 访问接口文档：** `http://localhost:8080/swagger-ui.html`

---

## 配置说明

主要配置在 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:          # MySQL 库名、用户名、密码
  data:
    redis:             # host、port、password
    elasticsearch:     # uri
    mongodb:           # uri 或 host/port/database
  rabbitmq:            # host、port、username、password

minio:
  endpoint:            # MinIO 服务地址
  access-key:
  secret-key:
  bucket-name:

jwt:
  secret:              # 生产环境务必修改！
  expiration:
  tokenHeader: Authorization
  tokenHead: Bearer

redis:
  key:
    prefix:
      authCode: portal:authCode:
  expire:
    authCode: 120      # 验证码过期时间（秒）

mybatis:
  mapper-locations: classpath*:com/**/mapper/*.xml
```

> ⚠️ **生产环境**请务必修改数据库密码、Redis 密码、MinIO 密钥及 JWT `secret`。

---

## 架构篇模块

### 整合 MyBatis

| 内容 | 说明 |
|------|------|
| Spring Boot 使用教程 | 项目基础搭建与常用注解 |
| MyBatis 使用教程 | Mapper、XML、动态 SQL |
| MyBatis Generator | 根据表结构自动生成 Model 与 Mapper |
| Lombok 使用教程 | `@Data`、`@Builder` 等注解简化代码 |
| Hutool 使用教程 | 工具类库常用功能 |
| 整合实践 | mall 整合 Spring Boot + MyBatis 搭建基本框架 |

**Druid 数据源监控：** 访问 `http://localhost:8080/druid`（需在 `SecurityConfig` 中放行该路径）。

---

### 整合 Swagger

| 内容 | 说明 |
|------|------|
| Swagger 使用教程 | 注解编写、接口分组 |
| Postman 增强 | 使用 Postman 配合 Swagger 测试接口 |
| 整合实践 | mall 整合 Swagger 实现在线 API 文档 |

**访问地址：**

- Swagger UI：`http://localhost:8080/swagger-ui.html`
- OpenAPI JSON：`http://localhost:8080/v3/api-docs`

---

### 整合 Redis

| 内容 | 说明 |
|------|------|
| Spring Data Redis 使用教程 | String、Hash、Set、List、ZSet 操作 |
| Redis 官方可视化工具 | RedisInsight 使用介绍 |
| 整合实践 | mall 整合 Redis 实现缓存功能 |

**示例接口（需登录）：** `/redis/*` — 演示各数据结构的 CRUD 操作。

---

### 整合 Spring Security

| 内容 | 说明 |
|------|------|
| 整合实践 | mall 整合 Spring Security 和 JWT 实现认证和授权 |

**认证流程：**

1. `POST /admin/login` 获取 JWT Token。
2. 后续请求携带 `Authorization: Bearer <token>`。
3. 方法级通过 `@PreAuthorize` 控制权限粒度。

**内置演示账号：**

| 用户名 | 密码 | 权限 |
|--------|------|------|
| `admin` | `123456` | 全部 `brand:*` 权限 |
| `macro` | `123456` | 仅 `brand:listAll` |

> `application.yml` 中的 `secure.ignored.urls` 当前未接入 `SecurityFilterChain`，如需匿名访问 `/sso/**` 等接口，请在 `SecurityConfig` 中手动添加 `permitAll` 规则。

---

### 整合 Elasticsearch

| 内容 | 说明 |
|------|------|
| Elasticsearch 使用教程 | 索引管理、文档 CRUD、全文检索 |
| 整合实践 | mall 整合 Elasticsearch 实现商品搜索 |

**主要功能：**

- 商品信息同步至 ES 索引
- 关键词全文检索
- 多条件过滤 + 聚合统计

---

### 整合 MongoDB

| 内容 | 说明 |
|------|------|
| MongoDB 使用教程 | Collection 操作、查询、索引 |
| 整合实践 | mall 整合 MongoDB 实现文档操作 |

**主要功能：**

- 浏览记录、操作日志等非结构化数据存储
- 使用 `MongoTemplate` / `Repository` 进行 CRUD

---

### 整合 RabbitMQ

| 内容 | 说明 |
|------|------|
| RabbitMQ 使用教程 | Exchange、Queue、Binding 概念与使用 |
| 整合实践 | mall 整合 RabbitMQ 实现延迟消息 |

**主要功能：**

- 订单超时取消（延迟队列）
- 消息可靠投递（ACK 机制）

---

### 整合 MinIO

| 内容 | 说明 |
|------|------|
| MinIO 使用教程 | Bucket 管理、文件上传/下载/删除 |
| 整合实践 | mall 整合 MinIO 实现文件上传 |

**主要功能：**

- 商品图片、附件等对象存储
- 生成预签名 URL 供前端直传

---

## 主要 API 一览

| 前缀 | 方法 | 说明 |
|------|------|------|
| `/admin/login` | POST | 后台登录，返回 JWT Token |
| `/admin/resourceList` | POST | 获取当前用户可访问资源列表（需登录） |
| `/brand/*` | GET/POST/PUT/DELETE | 品牌 CRUD、分页、详情（需登录 + 对应权限） |
| `/sso/getAuthCode` | GET | 获取会员验证码（需调整 Security 方可公开访问） |
| `/sso/verifyAuthCode` | POST | 校验会员验证码 |
| `/redis/*` | GET/POST | Redis 各数据结构演示（需登录） |
| `/search/*` | GET | 商品 ES 搜索（需登录） |
| `/mongo/*` | GET/POST | MongoDB 文档操作演示（需登录） |
| `/minio/*` | POST | 文件上传至 MinIO（需登录） |

> 统一响应封装为 `CommonResult`；分页列表使用 `CommonPage`。

---

## 认证与权限

```
# 1. 登录获取 Token
POST /admin/login?username=admin&password=123456

# 2. 携带 Token 访问受保护接口
GET /brand/list
Authorization: Bearer <token>
```

**SecurityConfig 当前放行规则：**

- 静态资源、Swagger 相关路径
- `OPTIONS /**`
- `POST /admin/login`

---

## 代码生成（MyBatis Generator）

项目包含 `generatorConfig.xml` 与 `generator.properties`，可根据表结构生成 Model 与 Mapper。

使用前请修改配置文件中的 JDBC 连接与包路径信息，然后执行：

```bash
mvn mybatis-generator:generate
```

---

## 包结构

```
com/
├── MallApplication.java          # 启动类，@MapperScan("com.mbg.mapper")
├── controller/                   # REST 控制器
├── service/
│   └── impl/                     # 业务实现
├── config/                       # Security、Redis、MyBatis、Swagger、MQ、MinIO 等配置
├── component/                    # JWT 过滤器、全局异常处理
├── common/                       # 统一返回 CommonResult、CommonPage、错误码、JWT 工具
└── mbg/                          # MyBatis Generator 生成的 Mapper 与实体（如 PmsBrand）
```

---

## 架构篇总结

| 模块 | 核心价值 |
|------|---------|
| MyBatis | ORM 持久层，支持复杂 SQL 与代码生成 |
| Swagger | 在线 API 文档，前后端联调利器 |
| Redis | 高性能缓存，验证码、Session、热点数据 |
| Spring Security | 认证授权，JWT 无状态鉴权 |
| Elasticsearch | 全文检索，商品搜索与聚合 |
| MongoDB | 文档存储，日志、行为数据 |
| RabbitMQ | 异步解耦，延迟消息、可靠投递 |
| MinIO | 对象存储，图片与文件管理 |
