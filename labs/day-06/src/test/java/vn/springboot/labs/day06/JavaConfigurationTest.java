package vn.springboot.labs.day06;

import static org.junit.jupiter.api.Assertions.assertSame;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class JavaConfigurationTest {
    record DeadlineSource(Clock clock) {}

    @Configuration(proxyBeanMethods = false)
    static class LabConfig {
        @Bean
        Clock fixtureClock() {
            return Clock.fixed(Instant.parse("2026-12-30T00:00:00Z"), ZoneOffset.UTC);
        }

        @Bean
        DeadlineSource deadlineSource(Clock clock) {
            return new DeadlineSource(clock);
        }
    }

    @Test
    void resolvesFactoryMethodDependenciesFromContext() {
        try (var context = new AnnotationConfigApplicationContext(LabConfig.class)) {
            assertSame(context.getBean(Clock.class), context.getBean(DeadlineSource.class).clock());
        }
    }
}
