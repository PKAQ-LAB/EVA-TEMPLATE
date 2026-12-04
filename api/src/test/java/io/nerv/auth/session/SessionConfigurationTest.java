package io.nerv.auth.session;

import org.junit.jupiter.api.Test;
import org.pkaq.core.auth.config.SessionConfigurationValidator;
import org.pkaq.core.properties.EvaConfig;
import org.pkaq.core.properties.EvaPropertiesConfiguration;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

class SessionConfigurationTest {
    @Test
    void shouldStartWithSessionDefaultsWithoutJwtSecret() {
        new ApplicationContextRunner().withInitializer(new ConfigDataApplicationContextInitializer())
                .withUserConfiguration(EvaPropertiesConfiguration.class, SessionConfigurationValidator.class)
                .withPropertyValues("spring.profiles.active=prod", "EVA_JWT_SECRET=")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    var session = context.getBean(EvaConfig.class).getAuth().getSession();
                    assertThat(session.isEnabled()).isTrue();
                    assertThat(session.getRotationInterval()).isEqualTo(Duration.ofMinutes(10));
                    assertThat(session.getIdleTimeout()).isEqualTo(Duration.ofDays(7));
                    assertThat(session.getAbsoluteTimeout()).isEqualTo(Duration.ofDays(30));
                    assertThat(context.getEnvironment().containsProperty("eva.jwt.secret")).isFalse();
                });
    }
}
