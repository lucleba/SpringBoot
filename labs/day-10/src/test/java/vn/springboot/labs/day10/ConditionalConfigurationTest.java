package vn.springboot.labs.day10;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class ConditionalConfigurationTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(MailConfiguration.class);

    @Test
    void doesNotEnableMailAdapterByDefault() {
        runner.run(context -> assertThat(context).doesNotHaveBean(MailAdapter.class));
    }

    @Test
    void enablesMailAdapterOnlyWhenExplicitlyConfigured() {
        runner.withPropertyValues("lab.mail.enabled=true")
                .run(context -> assertThat(context).hasSingleBean(MailAdapter.class));
    }

    record MailAdapter() {}

    @Configuration(proxyBeanMethods = false)
    static class MailConfiguration {
        @Bean
        @ConditionalOnProperty(prefix = "lab.mail", name = "enabled", havingValue = "true")
        MailAdapter mailAdapter() {
            return new MailAdapter();
        }
    }
}
