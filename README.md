# Template-API

用这个模板创建基于 EVA 的业务后端。模板已装配系统管理、认证、数据库访问、业务日志和文件上传。应用入口是 [WebBooter](api/src/main/java/io/nerv/WebBooter.java)，业务代码从 `api/src/main/java/io/nerv` 开始写。

## 先构建，再连接服务

准备 JDK 25 和本机 Gradle 9.5.1，确认能访问团队 Nexus 的 `maven-public` 下载组。在模板根目录执行以下命令。

```powershell
gradle --version
gradle :api:test :api:bootJar
```

默认生成 `api/build/libs/api-1.0.0.jar`。配置测试会加载开发、生产和租户配置，验证所选认证协议，无需连接 PostgreSQL 或 Redis。

| 认证方式 | 构建命令 | 运行命令 |
| --- | --- | --- |
| Session（默认） | `gradle :api:test :api:bootJar` | `java -jar api/build/libs/api-1.0.0.jar` |
| JWT | `gradle -PevaAuth=jwt :api:test :api:bootJar` | `java -jar api/build/jwt/libs/api-1.0.0-jwt.jar` |

认证协议在构建时选定。Gradle 只将选中的配置打包为 `config/eva/auth.yaml`。两套产物分别输出，部署时匹配对应的 PC 和移动客户端。

## 启动开发环境

先准备独立的 PostgreSQL 数据库和 Redis。默认单体模式使用 `eva` schema，数据库连接中的 `currentSchema` 要与 `EVA_STANDALONE_SCHEMA` 一致。已有库先核对下方的升级说明。

**首次建库**时，确认目标为空库、schema 和初始账号符合预期，再单次启用 Flyway 执行 [V1 初始化脚本](api/src/main/resources/db/migration/V1__INITDB.sql)。模板默认关闭 Flyway 和自动 baseline。[租户脚本](api/src/main/resources/db/tenant-migration/V1__TENANT_SCHEMA_BASE.sql) 用于租户 schema，旧 MySQL 脚本保存在 [历史目录](docs/legacy-migrations)。

以下示例假定开发库已初始化，已在本机注入 `EVA_DB_USERNAME`、`EVA_DB_PASSWORD` 和 `EVA_REDIS_PASSWORD`。

```powershell
$env:SPRING_PROFILES_ACTIVE = 'dev'
$env:EVA_DB_URL = 'jdbc:postgresql://localhost:5432/template_api?currentSchema=eva'
$env:EVA_REDIS_HOST = 'localhost'
java -jar api/build/libs/api-1.0.0.jar
```

日志出现 `WEB BOOTER STARTED` 后，可打开 [开发接口文档](http://localhost:9016/api/doc.html)。默认端口为 `9016`，路径前缀为 `/api`。端口被占用时，在启动前设置 `$env:SERVER_PORT = '9017'`。

## 添加业务功能

1. 在 `io.nerv` 下按业务建包。例如，商品的控制器、服务、Mapper 和模型放在 `io.nerv.product` 下。更换根包时同步检查启动类、组件与 Mapper 扫描、实体别名和 [启动包入口](api/build.gradle)。
2. 简单 HTTP 接口使用 `Ctrl`。需要通用 CRUD 时可使用 `StdCtrl`、`StdService` 和 `StdEntity`。控制器接收 BO，返回 VO，模型转换使用 MapStruct 和 `MapConvertConfig`。业务日志使用 `@BizLog`。
3. 将 Spring、数据源和 Redis 配置放在 [application.yaml](api/src/main/resources/application.yaml) 及其环境配置中。认证、权限、租户和上传配置放在 [config/eva](api/src/main/resources/config/eva)。新增接口时同步核对资源权限并验证允许和拒绝场景。

复制项目时保留 [AGENTS.md](AGENTS.md) 和 [开发规则](docs/DEVELOPMENT_RULES.md)。模块入口和测试目录见 [api 说明](api/README.md)。

## 部署配置

- **环境**由 `SPRING_PROFILES_ACTIVE` 选择。默认 `dev`，生产使用 `prod`，兼容旧环境名 `aliyun`。生产关闭接口文档并启用 Secure Cookie，显式配置数据库 URL、用户名、密码和 Redis 主机、密码。
- **Session** 由 Redis 共享。网页使用 HttpOnly Cookie，原生端使用 Bearer。默认活动满 10 分钟轮换会话 ID，空闲 7 天或首次登录满 30 天后重新登录。
- **JWT** 生产环境须显式提供至少 32 字节的 `EVA_JWT_SECRET`。切换 Spring profile 不会改变认证协议。
- **租户**默认关闭。采用独立 schema 时，设置 `EVA_MODE=platform`、`EVA_TENANT_ENABLE=true`、`EVA_TENANT_MODE=schema` 和 `EVA_CORE_SCHEMA`，并按项目规划准备主库与租户数据。
- **文件**通过 `EVA_UPLOAD_TEMP_PATH` 和 `EVA_UPLOAD_STORAGE_PATH` 指定临时目录与存储目录，部署时确认进程可写、正式文件可持久保存。

本地配有 `gradle/offline.gradle` 和 `gradle/activate.sh` 时，可额外使用 `gradle dist` 生成内网交付包。标准构建不依赖这两个文件。

## 升级 EVA

当前基线为 Spring Boot 4.2.0 和 EVA `1.2.0.2`。依赖统一在 [版本目录](gradle/libs.versions.toml) 中维护。EVA 仅从 Nexus 解析，发布后再手动更新版本。私服需要认证时，在 Gradle 用户目录配置 `nexusUsername` 和 `nexusPassword`。

| 模板依赖 | 用途 |
| --- | --- |
| `eva-auth-session` 或 `eva-auth-jwt` | 只加载所选的认证实现 |
| `eva-sys` | 系统管理及其 BO、VO 和服务实现 |
| `eva-web-mybatis`、`eva-log` | 在业务代码中直接使用 CRUD 基类和日志注解 |
| `eva-file` | 运行时加载文件上传与头像存储实现 |

**从旧版升级现库**时，请核对 `SYS_LOGIN_LOG.USER_NAME` 姓名快照列、已退役的生成器菜单与资源，以及 Flyway 的 V1 校验和。新库 V1 已同步这些变化。既有数据库需要单独的迁移方案，禁止重跑 V1 或自动修复历史。
