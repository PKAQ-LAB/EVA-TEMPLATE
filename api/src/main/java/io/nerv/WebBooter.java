package io.nerv;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

/**
 * 应用启动入口，同时扫描应用业务包与 EVA 组件。
 *
 * @author PKAQ
 * @date 2026-11-02
 */
@EnableCaching
@SpringBootApplication(scanBasePackages = {"io.nerv", "org.pkaq"})
// MyBatis 通过 Boot 自动配置包查找 @Mapper，和组件扫描分别注册。
@AutoConfigurationPackage(basePackages = {"io.nerv", "org.pkaq"})
public class WebBooter implements CommandLineRunner {
    // 与 EVA 宿主一致，启动标记和接口文档入口使用同一个日志分类。
    private static final Logger log = LoggerFactory.getLogger(WebBooter.class);

    /**
     * 启动应用；字典初始化由 EVA 自身组件管理。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        var context = SpringApplication.run(WebBooter.class, args);
        var environment = context.getEnvironment();

        // 使用实际监听端口，生产环境关闭文档时不展示入口。
        String port = environment.getProperty("local.server.port");
        if (port != null && environment.getProperty("springdoc.swagger-ui.enabled", Boolean.class, true)
                && environment.getProperty("springdoc.api-docs.enabled", Boolean.class, true)) {
            String scheme = environment.getProperty("server.ssl.enabled", Boolean.class, false) ? "https" : "http";
            String contextPath = environment.getProperty("server.servlet.context-path", "");
            String docsPath = environment.getProperty("springdoc.swagger-ui.path", "/swagger-ui.html");
            String baseUrl = scheme + "://localhost:" + port + ("/".equals(contextPath) ? "" : contextPath);
            log.info("Knife4j: {}/doc.html", baseUrl);
            log.info("Swagger UI: {}{}", baseUrl, docsPath);
        }
    }

    /**
     * 在宿主启动时记录 EVA 启动标记。
     *
     * @param args 启动参数
     */
    @Override
    public void run(String... args) {
        log.info(" ------------------ WEB BOOTER STARTED ------------------ ");
    }
}
