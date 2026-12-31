package vn.springboot.login.identity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class IdentityApplicationTest {
    @LocalServerPort
    private int port;

    @Test
    void startsAnEmbeddedHttpServer() {
        assertThat(port).isPositive();
    }
}
