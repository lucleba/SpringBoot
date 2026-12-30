package vn.springboot.labs.day05;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.stereotype.Component;
import vn.springboot.labs.outside.OutsideComponent;

class ComponentScanTest {
    @Component
    static class InsideComponent {}

    @Test
    void scansOnlyTheLabPackage() {
        try (var context = new AnnotationConfigApplicationContext("vn.springboot.labs.day05")) {
            assertEquals(1, context.getBeansOfType(InsideComponent.class).size());
            assertTrue(context.getBeansOfType(OutsideComponent.class).isEmpty());
        }
    }
}
