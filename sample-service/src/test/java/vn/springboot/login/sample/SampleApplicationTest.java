package vn.springboot.login.sample;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SampleApplicationTest {
    @LocalServerPort
    private int port;

    @Test
    void startsAnEmbeddedHttpServer() {
        assertThat(port).isPositive();
    }
}
