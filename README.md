# Mall-demo

基于 **Spring Boot 3** 的商城后端演示项目，整合 **Spring Security + JWT**、**MyBatis**、**Redis**、**Druid** 与 **SpringDoc（Swagger）**，提供后台登录、商品品牌 CRUD、会员验证码与 Redis 结构示例等接口。风格与 [macrozheng/mall-learning](https://github.com/macrozheng/mall-learning) 中的 mall-tiny 一脉相承。

## 技术栈

| 类别 | 说明 |
|------|------|
| 运行时 | Java 17 |
| 框架 | Spring Boot 3.3.5（Web、AOP、Actuator、Security） |
| 持久层 | MyBatis 3.0.3、PageHelper、Druid |
| 缓存 | Spring Data Redis（Lettuce） |
| 安全 | Spring Security、JJWT（HS512） |
| 文档 | SpringDoc OpenAPI 3（Swagger UI） |
| 工具 | Lombok、Hutool |

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.x（默认库名 `mall_tiny`）
- Redis（默认本机 `6379`）

仓库内未附带 SQL 脚本，需自行创建数据库并导入与 **mall-tiny** 兼容的表结构（至少包含 `pms_brand` 等与 `PmsBrandMapper` 对应的表）。

## 快速开始

1. 创建数据库并配置连接（默认见下）。
2. 启动 Redis。
3. 在项目根目录执行：

```bash
mvn spring-boot:run
```

或使用 IDE 运行主类：`com.MallApplication`。

4. 服务默认地址：`http://localhost:8080`

## 配置说明

主要配置在 `src/main/resources/application.yml`：

- **数据源**：`spring.datasource`（库名、用户名、密码等）
- **Redis**：`spring.data.redis`
- **JWT**：`jwt.secret`、`jwt.expiration`、`jwt.tokenHeader`、`jwt.tokenHead`（请求头一般为 `Authorization: Bearer <token>`）
- **验证码 Redis 前缀与过期**：`redis.key.prefix.authCode`、`redis.key.expire.authCode`
- **MyBatis**：`mybatis.mapper-locations`（含 `classpath*:com/**/mapper/*.xml`）
- **接口文档**：`springdoc`（扫描包 `com.controller`）

生产环境请务必修改默认数据库密码、Redis 密码及 **JWT `secret`**。

## 接口文档（Swagger）

浏览器访问：

- **Swagger UI**：<http://localhost:8080/swagger-ui.html>
- **OpenAPI JSON**：<http://localhost:8080/v3/api-docs>

## 认证与权限

- **登录**：`POST /admin/login`，表单或查询参数 `username`、`password`。
- **受保护接口**：除下方放行规则外，需在请求头携带 JWT，例如：  
  `Authorization: Bearer <登录返回的 token>`

当前 `SecurityConfig` 中显式放行的包括：静态资源、Swagger 相关路径、`OPTIONS /**`、`POST /admin/login`。

> 说明：`application.yml` 里 `secure.ignored.urls` 与 `IgnoreUrlsConfig` 目前未接入 `SecurityFilterChain`；若需要匿名访问会员接口（`/sso/**`）或 Druid 监控等，需在 `SecurityConfig` 中自行增加 `permitAll` 规则。

### 内置演示账号（内存用户，见 `UmsAdminServiceImpl`）

| 用户名 | 密码 | 权限概要 |
|--------|------|----------|
| `admin` | `123456` | 品牌增删改查、列表、全量列表等全部 `brand:*` |
| `macro` | `123456` | 仅 `brand:listAll` |

登录成功后调用品牌等接口时，需满足方法级 `@PreAuthorize` 对应权限。

## 主要 API 一览

| 前缀 | 说明 |
|------|------|
| `POST /admin/login` | 后台登录，返回 token |
| `POST /admin/resourceList` | 获取当前用户可访问资源列表（需登录） |
| `/brand/*` | 品牌 CRUD、分页、详情（需登录 + 对应权限） |
| `/sso/getAuthCode`、`/sso/verifyAuthCode` | 会员验证码（当前安全配置下通常需已登录；若需公开访问请调整 Security） |
| `/redis/*` | Redis String / Hash / Set / List 演示（需登录） |

统一响应封装为 `CommonResult`；分页列表使用 `CommonPage`。

## 代码生成（MyBatis Generator）

项目包含 `generatorConfig.xml` 与 `generator.properties`，可用于根据表结构生成 Model 与 Mapper。使用前请按本地环境修改配置文件中的 JDBC 与包路径等信息。

## 模块与包结构（简要）

- `com`：启动类 `MallApplication`，`@MapperScan("com.mbg.mapper")`
- `com.controller`：REST 控制器
- `com.service` / `com.service.impl`：业务实现
- `com.config`：Security、Redis、MyBatis、Swagger 等配置
- `com.component`：JWT 过滤器与异常处理
- `com.common`：统一返回、JWT 工具、错误码等
- `com.mbg`：MyBatis 生成或手写的 Mapper 与实体（如 `PmsBrand`）

