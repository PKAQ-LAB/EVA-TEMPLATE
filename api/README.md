# api 模块

应用主包为 `io.nerv`，入口 `io.nerv.WebBooter`。业务代码按领域包组织；基础认证、权限、系统管理由 Nexus 中 TOML 锁定版本的 EVA 模块提供。构建、环境变量和数据库初始化说明见项目根README。

宿主扫描 `io.nerv` 和 `org.pkaq` 下的组件及 Mapper，启用 Spring 缓存。启动时记录 `WEB BOOTER STARTED`，启用接口文档时还会打印当前 Springdoc 地址。

两种认证配置放在 `src/main/resources/config/eva/auth-session.yaml` 和 `auth-jwt.yaml`。Gradle 将选中的一份打包为 `config/eva/auth.yaml`。协议专属测试位于 `src/test/java/io/nerv/auth/session` 和 `jwt`，测试任务会运行公共测试及所选协议的测试。
