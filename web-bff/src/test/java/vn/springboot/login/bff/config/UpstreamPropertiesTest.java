package vn.springboot.login.bff.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

class UpstreamPropertiesTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(BindingConfiguration.class)
            .withPropertyValues(
                    "login.upstream.identity-origin=https://identity.example.test",
                    "login.upstream.sample-origin=https://sample.example.test",
                    "login.upstream.connect-timeout=1500ms",
                    "login.upstream.read-timeout=4s");

    @Test
    void bindsOriginsAndDurations() {
        runner.run(context -> {
            assertThat(context).hasNotFailed();
            var properties = context.getBean(UpstreamProperties.class);
            assertThat(properties.identityOrigin()).isEqualTo(URI.create("https://identity.example.test"));
            assertThat(properties.connectTimeout()).isEqualTo(Duration.ofMillis(1500));
        });
    }

    @Test
    void failsStartupWhenAnOriginContainsCredentials() {
        runner.withPropertyValues("login.upstream.sample-origin=https://user@example.test")
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void failsStartupWhenTimeoutIsNonPositive() {
        runner.withPropertyValues("login.upstream.read-timeout=0s")
                .run(context -> assertThat(context).hasFailed());
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(UpstreamProperties.class)
    static class BindingConfiguration {}
}
