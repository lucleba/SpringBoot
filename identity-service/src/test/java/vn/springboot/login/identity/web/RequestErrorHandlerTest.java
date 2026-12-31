package vn.springboot.login.identity.web;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(RequestErrorHandlerTest.TestController.class)
class RequestErrorHandlerTest {
    @LocalServerPort
    private int port;

    @Test
    void returnsSafeProblemDetailsForInvalidJson() throws Exception {
        var response = post("{\"password\":\"sensitive-secret\",");
        assertProblem(response);
    }

    @Test
    void returnsSafeProblemDetailsForMissingField() throws Exception {
        var response = post("{}");
        assertProblem(response);
    }

    private HttpResponse<String> post(String payload) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/test/requests"))
                .timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }

    private static void assertProblem(HttpResponse<String> response) {
        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.headers().firstValue("content-type")).hasValueSatisfying(
                value -> assertThat(value).startsWith("application/problem+json"));
        var correlationId = response.headers().firstValue("x-correlation-id").orElseThrow();
        assertThat(correlationId).isNotBlank();
        assertThat(response.body()).contains("Invalid request", correlationId)
                .doesNotContain("sensitive-secret", "password");
    }

    @RestController
    static class TestController {
        @PostMapping("/test/requests")
        ResponseEntity<Void> accept(@Valid @RequestBody Request request) {
            return ResponseEntity.noContent().build();
        }

        record Request(@NotBlank String required) {}
    }
}
