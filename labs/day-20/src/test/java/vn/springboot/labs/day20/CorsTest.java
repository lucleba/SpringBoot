package vn.springboot.labs.day20;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CorsTest {
    @LocalServerPort
    private int port;

    @Test
    void permitsTrustedOriginAndGetPreflight() throws Exception {
        var get = send(HttpRequest.newBuilder(uri()).header("Origin", "https://app.example.test").GET().build());
        assertThat(get.statusCode()).isEqualTo(200);
        assertThat(get.headers().firstValue("access-control-allow-origin")).hasValue("https://app.example.test");
        assertThat(get.headers().firstValue("access-control-allow-credentials")).hasValue("true");
        var preflight = send(HttpRequest.newBuilder(uri())
                .header("Origin", "https://app.example.test")
                .header("Access-Control-Request-Method", "GET")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody()).build());
        assertThat(preflight.statusCode()).isEqualTo(200);
        assertThat(preflight.headers().firstValue("access-control-allow-methods")).hasValueSatisfying(
                methods -> assertThat(methods).contains("GET"));
    }

    @Test
    void rejectsUntrustedOriginAndUnapprovedMethod() throws Exception {
        var untrusted = send(HttpRequest.newBuilder(uri())
                .header("Origin", "https://attacker.example.test").GET().build());
        assertThat(untrusted.statusCode()).isEqualTo(403);
        var postPreflight = send(HttpRequest.newBuilder(uri())
                .header("Origin", "https://app.example.test")
                .header("Access-Control-Request-Method", "POST")
                .method("OPTIONS", HttpRequest.BodyPublishers.noBody()).build());
        assertThat(postPreflight.statusCode()).isEqualTo(403);
    }

    private URI uri() {
        return URI.create("http://localhost:" + port + "/api/items");
    }

    private HttpResponse<String> send(HttpRequest request) throws Exception {
        try (var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @RestController
    static class LabApplication implements WebMvcConfigurer {
        @Override
        public void addCorsMappings(CorsRegistry registry) {
            registry.addMapping("/api/**")
                    .allowedOrigins("https://app.example.test")
                    .allowedMethods("GET")
                    .allowedHeaders("Content-Type")
                    .allowCredentials(true);
        }

        @GetMapping("/api/items")
        String items() {
            return "ok";
        }
    }
}
