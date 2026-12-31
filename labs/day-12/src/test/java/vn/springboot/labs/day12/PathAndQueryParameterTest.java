package vn.springboot.labs.day12;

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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PathAndQueryParameterTest {
    @LocalServerPort
    private int port;

    @Test
    void bindsPathVariableAndOptionalQueryParameter() throws Exception {
        assertThat(get("/items/42?view=short").body()).isEqualTo("42:short");
        assertThat(get("/items/42").body()).isEqualTo("42:full");
    }

    @Test
    void rejectsMissingOrWronglyTypedPathVariable() throws Exception {
        assertThat(get("/items/abc").statusCode()).isEqualTo(400);
        assertThat(get("/items/").statusCode()).isEqualTo(404);
    }

    private HttpResponse<String> get(String path) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                .timeout(Duration.ofSeconds(5)).GET().build();
        try (var client = HttpClient.newHttpClient()) {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        }
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @RestController
    static class LabApplication {
        @GetMapping("/items/{id}")
        String item(@PathVariable long id, @RequestParam(defaultValue = "full") String view) {
            return id + ":" + view;
        }
    }
}
