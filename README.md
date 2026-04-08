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
- [项目目录结构](#项目目录结构)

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

### 1. 初始化环境
- 创建 MySQL 数据库（默认库名 `mall_tiny`），并配置数据库连接（见下方配置说明）。
- 依次启动中间件：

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

### 2. 启动项目
```bash
mvn spring-boot:run
```
或在 IDE 中运行主类 `com.MallTinyApplication`（核心启动类）。

### 3. 访问地址
- 服务默认地址：`http://localhost:8080`
- 接口文档地址：`http://localhost:8080/swagger-ui.html`
- Druid 数据源监控：`http://localhost:8080/druid`（需在 `SecurityConfig` 中放行该路径）

---

## 配置说明

核心配置文件位于 `src/main/resources/application.yml`，关键配置项如下：

```yaml
spring:
  datasource:          # MySQL 连接配置（库名、用户名、密码）
    url: jdbc:mysql://localhost:3306/mall_tiny?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  data:
    redis:             # Redis 连接（host/port/password）
      host: localhost
      port: 6379
      password: 
    elasticsearch:     # ES 连接 URI
      uris: http://localhost:9200
    mongodb:           # MongoDB 连接（uri 或 host/port/database）
      host: localhost
      port: 27017
      database: mall_tiny
  rabbitmq:            # RabbitMQ 连接
    host: localhost
    port: 5672
    username: guest
    password: guest

# MinIO 配置
minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket-name: mall-tiny

# JWT 配置（生产环境务必修改 secret）
jwt:
  secret: mall-tiny-demo-secret # 生产环境强制修改
  expiration: 3600000 # Token 过期时间（毫秒）
  tokenHeader: Authorization
  tokenHead: Bearer

# Redis 验证码配置
redis:
  key:
    prefix:
      authCode: portal:authCode:
  expire:
    authCode: 120      # 验证码过期时间（秒）

# MyBatis 配置
mybatis:
  mapper-locations: classpath*:com/**/mapper/*.xml # MBG 生成的Mapper.xml路径
  type-aliases-package: com.mbg.model
```

> ⚠️ **生产环境注意事项**：务必修改数据库密码、Redis 密码、MinIO 密钥及 JWT `secret`，避免默认密钥泄露。

---

## 架构篇模块

### 整合 MyBatis
| 内容 | 说明 |
|------|------|
| 核心配置 | `MyBatisConfig.java` 配置分页插件、Mapper 扫描路径 |
| 代码生成 | 基于 `generatorConfig.xml` + `generator.properties` 自动生成 Model/Mapper |
| SQL 管理 | 自动生成的 Mapper.xml 存放于 `resources/com.mbg.mapper/`，自定义 SQL 存放于 `resources/dao/` |
| 数据源监控 | Druid 配置，访问 `http://localhost:8080/druid` 查看连接池、SQL 执行情况 |

### 整合 Swagger
| 内容 | 说明 |
|------|------|
| 核心配置 | `Swagger2Config.java` 配置文档分组、接口认证（JWT Token 携带） |
| 访问地址 | Swagger UI：`http://localhost:8080/swagger-ui.html`；OpenAPI JSON：`http://localhost:8080/v3/api-docs` |
| 接口测试 | 支持在 Swagger 中携带 JWT Token 测试受保护接口 |

### 整合 Redis
| 内容 | 说明 |
|------|------|
| 核心配置 | `RedisConfig.java` 配置序列化方式、RedisTemplate 定制 |
| 功能演示 | 接口前缀 `/redis/*` 演示 String/Hash/Set/List/ZSet 等数据结构 CRUD（需登录） |
| 业务场景 | 验证码缓存、登录态缓存、热点数据缓存 |

### 整合 Spring Security
| 内容 | 说明 |
|------|------|
| 核心配置 | `SecurityConfig.java` 配置认证规则、白名单、权限拦截；`MallSecurityConfig.java` 扩展安全配置 |
| 认证组件 | `JwtAuthenticationTokenFilter`（JWT 过滤器）、`RestAuthenticationEntryPoint`（未登录返回定制）、`RestfulAccessDeniedHandler`（无权限返回定制） |
| 权限控制 | 方法级权限通过 `@PreAuthorize` 实现，如 `@PreAuthorize("hasAuthority('brand:listAll')")` |
| 内置账号 | admin/123456（全权限）、macro/123456（仅 brand:listAll 权限） |

### 整合 Elasticsearch
| 内容 | 说明 |
|------|------|
| 核心结构 | `nosql/elasticsearch/document`（ES 文档实体，如 EsProduct）、`nosql/elasticsearch/repository`（数据访问层） |
| 自定义查询 | `dao/EsProductDao.java` + `resources/dao/EsProductDao.xml` 实现复杂检索 |
| 核心功能 | 商品信息同步至 ES 索引、关键词全文检索、多条件过滤 + 聚合统计 |

### 整合 MongoDB
| 内容 | 说明 |
|------|------|
| 核心结构 | `nosql/mongodb/document`（文档实体，如 MemberReadHistory）、`nosql/mongodb/repository`（数据访问层） |
| 操作方式 | 支持 `MongoTemplate`（灵活查询）、`MongoRepository`（通用 CRUD） |
| 业务场景 | 浏览记录、操作日志等非结构化/半结构化数据存储 |

### 整合 RabbitMQ
| 内容 | 说明 |
|------|------|
| 核心配置 | `RabbitMqConfig.java` 配置交换机、队列、绑定关系、延迟队列参数 |
| 消息模型 | `QueueEnum.java` 定义队列枚举（如取消订单队列）；`CancelOrderSender`（消息发送者）、`CancelOrderReceiver`（消息接收者） |
| 核心功能 | 订单超时取消（延迟队列）、消息可靠投递（ACK 机制） |

### 整合 MinIO
| 内容 | 说明 |
|------|------|
| 核心配置 | 配置文件中 `minio` 节点指定 endpoint/access-key/secret-key/bucket-name |
| 核心功能 | 商品图片/附件上传、预签名 URL 生成（前端直传）、文件下载/删除 |
| 接口演示 | 接口前缀 `/minio/*` 演示文件上传（需登录） |

---

## 主要 API 一览

| 接口前缀 | 请求方法 | 功能说明 | 权限要求 |
|----------|----------|----------|----------|
| `/admin/login` | POST | 后台登录，返回 JWT Token | 匿名可访问 |
| `/admin/resourceList` | POST | 获取当前用户可访问资源列表 | 登录后访问 |
| `/brand/*` | GET/POST/PUT/DELETE | 品牌 CRUD、分页、详情 | 登录 + 对应权限（如 brand:add） |
| `/sso/getAuthCode` | GET | 获取会员验证码 | 需配置白名单后匿名访问 |
| `/sso/verifyAuthCode` | POST | 校验会员验证码 | 需配置白名单后匿名访问 |
| `/redis/*` | GET/POST | Redis 数据结构操作演示 | 登录后访问 |
| `/search/*` | GET | 商品 ES 全文检索 | 登录后访问 |
| `/mongo/*` | GET/POST | MongoDB 文档操作演示 | 登录后访问 |
| `/minio/*` | POST | 文件上传至 MinIO | 登录后访问 |

> 所有接口统一响应格式：`CommonResult`（包含 code/message/data）；分页接口返回 `CommonPage` 封装分页数据。

---

## 认证与权限

### 认证流程
1. 登录获取 Token：
   ```bash
   POST /admin/login?username=admin&password=123456
   # 返回示例：{"code":200,"message":"操作成功","data":"eyJhbGciOiJIUzUxMiJ9..."}
   ```
2. 携带 Token 访问受保护接口：
   ```bash
   GET /brand/list
   Headers: Authorization: Bearer <token>
   ```

### 白名单配置
- 核心配置类：`IgnoreUrlsConfig.java`（白名单资源路径配置）
- 默认放行路径：静态资源、Swagger 相关路径、`OPTIONS /**`、`POST /admin/login`
- 如需开放 `/sso/**` 等接口，需在 `SecurityConfig` 中手动添加 `permitAll()` 规则。

---

## 代码生成（MyBatis Generator）

项目内置 MyBatis 代码生成器，可根据 MySQL 表结构自动生成 Model、Mapper 接口、Mapper.xml。

### 配置文件
- 核心配置：`src/main/resources/generatorConfig.xml`（配置生成规则、表映射）
- 数据库连接：`src/main/resources/generator.properties`（配置 JDBC 连接、包路径）

### 生成命令
```bash
# 修改 generator.properties 中的数据库连接后执行
mvn mybatis-generator:generate
```

### 生成结果
- Model 类：`src/main/java/com/mbg/model/`（如 PmsBrand.java、PmsBrandExample.java）
- Mapper 接口：`src/main/java/com/mbg/mapper/`（如 PmsBrandMapper.java）
- Mapper.xml：`src/main/resources/com/mbg/mapper/`（如 PmsBrandMapper.xml）

---

## 项目目录结构

```
mall/
├── pom.xml                          # Maven 依赖配置
└── src
    ├── main
    │   ├── java
    │   │   └── com
    │   │       ├── MallTinyApplication.java       # 项目启动类（@MapperScan 扫描Mapper）
    │   │       ├── common                         # 通用封装/工具类
    │   │       │   ├── api                        # API 通用返回封装
    │   │       │   │   ├── CommonPage.java        # 分页数据封装
    │   │       │   │   ├── CommonResult.java      # 通用返回结果
    │   │       │   │   ├── IErrorCode.java        # 返回码接口
    │   │       │   │   └── ResultCode.java        # 返回码枚举
    │   │       │   └── utils                      # 工具类
    │   │       │       └── JwtTokenUtil.java      # JWT Token 生成/解析工具
    │   │       ├── component                      # 核心组件
    │   │       │   ├── CancelOrderReceiver.java   # 取消订单消息消费者
    │   │       │   ├── CancelOrderSender.java     # 取消订单消息生产者
    │   │       │   ├── JwtAuthenticationTokenFilter.java # JWT 认证过滤器
    │   │       │   ├── RestAuthenticationEntryPoint.java # 未登录定制返回
    │   │       │   └── RestfulAccessDeniedHandler.java   # 无权限定制返回
    │   │       ├── config                         # 配置类
    │   │       │   ├── GlobalCorsConfig.java      # 全局跨域配置
    │   │       │   ├── IgnoreUrlsConfig.java      # 安全白名单配置
    │   │       │   ├── MallSecurityConfig.java    # 商城安全扩展配置
    │   │       │   ├── MyBatisConfig.java         # MyBatis 配置（分页插件等）
    │   │       │   ├── RabbitMqConfig.java        # RabbitMQ 队列/交换机配置
    │   │       │   ├── RedisConfig.java           # Redis 序列化/模板配置
    │   │       │   ├── SecurityConfig.java        # Spring Security 核心配置
    │   │       │   └── Swagger2Config.java        # Swagger 文档配置
    │   │       ├── controller                     # 控制器层
    │   │       │   └── EsProductController.java   # ES 商品检索接口示例
    │   │       ├── dao                            # 自定义DAO层（复杂SQL）
    │   │       │   └── EsProductDao.java          # ES 商品自定义查询
    │   │       ├── domain                         # 领域模型
    │   │       │   └── AdminUserDetails.java      # 登录用户信息封装
    │   │       ├── dto                            # 数据传输对象
    │   │       │   └── QueueEnum.java             # 消息队列枚举
    │   │       ├── mbg                            # MyBatis Generator 生成代码
    │   │       │   ├── CommentGenerator.java      # 自定义注释生成器
    │   │       │   ├── Generator.java             # 代码生成工具主类
    │   │       │   ├── mapper                     # 自动生成的Mapper接口
    │   │       │   │   └── PmsBrandMapper.java    # 品牌Mapper示例
    │   │       │   └── model                      # 自动生成的实体/Example
    │   │       │       ├── PmsBrand.java          # 品牌实体
    │   │       │       └── PmsBrandExample.java   # 品牌查询条件封装
    │   │       ├── nosql                          # 非关系型数据库操作
    │   │       │   ├── elasticsearch              # Elasticsearch 操作
    │   │       │   │   ├── document               # ES 文档实体
    │   │       │   │   │   └── EsProduct.java     # 商品ES文档
    │   │       │   │   └── repository             # ES 数据访问层
    │   │       │   │       └── EsProductRepository.java
    │   │       │   └── mongodb                    # MongoDB 操作
    │   │       │       ├── document               # MongoDB 文档实体
    │   │       │       │   └── MemberReadHistory.java # 会员浏览记录
    │   │       │       └── repository             # MongoDB 数据访问层
    │   │       │           └── MemberReadHistoryRepository.java
    │   │       └── service                        # 业务逻辑层
    │   │           ├── UmsAdminService.java       # 后台用户服务接口
    │   │           └── impl                       # 业务逻辑实现
    │   │               └── UmsAdminServiceImpl.java
    │   └── resources
    │       ├── application.yml                    # SpringBoot 核心配置
    │       ├── generator.properties               # MBG 数据库连接配置
    │       ├── generatorConfig.xml                # MBG 代码生成规则配置
    │       ├── com.mbg.mapper                     # MBG 生成的Mapper.xml
    │       │   └── PmsBrandMapper.xml
    │       └── dao                                # 自定义DAO的Mapper.xml
    │           └── EsProductDao.xml
    └── test
        └── java
            └── com
                └── MallTinyApplicationTests.java  # 单元测试基础类
```

---

## 架构篇总结

| 模块 | 核心价值 | 核心文件/目录 |
|------|---------|---------------|
| MyBatis | ORM 持久层，支持复杂 SQL 与代码生成 | `MyBatisConfig.java`、`mbg/`、`resources/com.mbg.mapper/` |
| Swagger | 在线 API 文档，前后端联调利器 | `Swagger2Config.java`、`/swagger-ui.html` |
| Redis | 高性能缓存，验证码/Session/热点数据 | `RedisConfig.java`、`common/utils/` |
| Spring Security | 认证授权，JWT 无状态鉴权 | `SecurityConfig.java`、`JwtAuthenticationTokenFilter.java` |
| Elasticsearch | 全文检索，商品搜索与聚合 | `nosql/elasticsearch/`、`EsProductController.java` |
| MongoDB | 文档存储，日志/行为数据存储 | `nosql/mongodb/`、`MemberReadHistory.java` |
| RabbitMQ | 异步解耦，延迟消息/可靠投递 | `RabbitMqConfig.java`、`CancelOrderSender/Receiver.java` |
| MinIO | 对象存储，图片/文件管理 | `application.yml` 中 minio 配置、`/minio/*` 接口 |