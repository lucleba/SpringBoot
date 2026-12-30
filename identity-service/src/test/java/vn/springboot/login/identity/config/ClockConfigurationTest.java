package vn.springboot.login.identity.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class ClockConfigurationTest {
    @Test
    void exposesOneSharedUtcClock() {
        try (var context = new AnnotationConfigApplicationContext(ClockConfiguration.class)) {
            assertThat(context.getBeansOfType(Clock.class)).hasSize(1);
            Clock clock = context.getBean(Clock.class);
            assertThat(clock.getZone()).isEqualTo(ZoneOffset.UTC);
            assertThat(context.getBean(Clock.class)).isSameAs(clock);
        }
    }
}
