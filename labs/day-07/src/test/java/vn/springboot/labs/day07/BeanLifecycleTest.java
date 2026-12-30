package vn.springboot.labs.day07;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

class BeanLifecycleTest {
    static class Connection {
        private boolean active;

        public void open() {
            active = true;
        }

        public void close() {
            active = false;
        }
    }

    record RequestState() {}

    @Configuration(proxyBeanMethods = false)
    static class LabConfig {
        @Bean(initMethod = "open", destroyMethod = "close")
        Connection connection() {
            return new Connection();
        }

        @Bean
        @Scope("prototype")
        RequestState requestState() {
            return new RequestState();
        }
    }

    @Test
    void closesTheSharedBeanAndCreatesDistinctPrototypes() {
        Connection connection;
        try (var context = new AnnotationConfigApplicationContext(LabConfig.class)) {
            connection = context.getBean(Connection.class);
            assertTrue(connection.active);
            assertSame(connection, context.getBean(Connection.class));
            assertNotSame(context.getBean(RequestState.class), context.getBean(RequestState.class));
        }
        assertFalse(connection.active);
    }
}
