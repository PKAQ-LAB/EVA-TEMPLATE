package io.nerv.auth.jwt;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.pkaq.core.auth.config.JwtConfiguration;
import org.pkaq.core.properties.EvaPropertiesConfiguration;
import org.pkaq.core.properties.Jwt;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class JwtConfigurationTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer())
            .withUserConfiguration(EvaPropertiesConfiguration.class, JwtConfiguration.class);

    @Test
    void shouldBindProductionSigningKey() {
        runner.withPropertyValues("spring.profiles.active=prod",
                "EVA_JWT_SECRET=isolated-production-test-key-at-least-32-bytes").run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(Jwt.class).getSecret()).startsWith("isolated-production-test");
                });
    }

    @ParameterizedTest
    @ValueSource(strings = {"prod", "aliyun", "dev,prod", "dev,aliyun"})
    void shouldRequireSigningKeyInProduction(String profiles) {
        runner.withPropertyValues("spring.profiles.active=" + profiles, "EVA_JWT_SECRET=").run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).hasMessageContaining("eva.jwt.secret");
        });
    }
}
