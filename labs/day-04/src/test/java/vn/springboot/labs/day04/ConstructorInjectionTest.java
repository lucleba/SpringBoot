package vn.springboot.labs.day04;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class ConstructorInjectionTest {
    interface Recipient {
        String name();
    }

    static class WelcomeMessage {
        private final Recipient recipient;

        WelcomeMessage(Recipient recipient) {
            this.recipient = recipient;
        }

        String text() {
            return "Xin chào " + recipient.name();
        }
    }

    @Test
    void containerWiresConstructorAndAllowsAnotherAdapter() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.registerBean(Recipient.class, () -> () -> "An");
            context.registerBean(WelcomeMessage.class);
            context.refresh();

            assertEquals("Xin chào An", context.getBean(WelcomeMessage.class).text());
            assertEquals("Xin chào Bình", new WelcomeMessage(() -> "Bình").text());
        }
    }
}
