package vn.springboot.labs.day18;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaginationTest {
    @LocalServerPort
    private int port;
    private final JsonMapper json = JsonMapper.builder().build();

    @Test
    void returnsStablePageAndTotal() throws Exception {
        var response = get("/items?page=1&size=2&sort=name&direction=asc");
        assertThat(response.statusCode()).isEqualTo(200);
        var body = json.readTree(response.body());
        assertThat(body.get("totalElements").asInt()).isEqualTo(5);
        assertThat(body.get("page").asInt()).isEqualTo(1);
        assertThat(body.get("items").size()).isEqualTo(2);
        assertThat(body.get("items").get(0).get("name").asString()).isEqualTo("Mia");
        assertThat(body.get("items").get(1).get("name").asString()).isEqualTo("Nora");
    }

    @Test
    void supportsDescendingOrderAndEmptyPage() throws Exception {
        var first = json.readTree(get("/items?page=0&size=2&sort=id&direction=desc").body());
        assertThat(first.get("items").get(0).get("id").asInt()).isEqualTo(5);
        var empty = json.readTree(get("/items?page=3&size=2").body());
        assertThat(empty.get("items").size()).isZero();
        assertThat(empty.get("totalElements").asInt()).isEqualTo(5);
    }

    @Test
    void rejectsUnboundedOrUnknownParameters() throws Exception {
        assertThat(get("/items?page=-1").statusCode()).isEqualTo(400);
        assertThat(get("/items?size=51").statusCode()).isEqualTo(400);
        assertThat(get("/items?sort=passwordHash").statusCode()).isEqualTo(400);
        assertThat(get("/items?direction=sideways").statusCode()).isEqualTo(400);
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
        private static final List<Item> ITEMS = List.of(
                new Item(1, "Nora"), new Item(2, "Ada"), new Item(3, "Zoe"),
                new Item(4, "Mia"), new Item(5, "Bea"));

        @GetMapping("/items")
        PageSlice items(@RequestParam(defaultValue = "0") int page,
                @RequestParam(defaultValue = "20") int size,
                @RequestParam(defaultValue = "id") String sort,
                @RequestParam(defaultValue = "asc") String direction) {
            if (page < 0 || page > 1000 || size < 1 || size > 50) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            Comparator<Item> comparator = switch (sort) {
                case "id" -> Comparator.comparingInt(Item::id);
                case "name" -> Comparator.comparing(Item::name).thenComparingInt(Item::id);
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            };
            if (direction.equals("desc")) {
                comparator = comparator.reversed();
            } else if (!direction.equals("asc")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            }
            var ordered = ITEMS.stream().sorted(comparator).toList();
            int from = Math.min(page * size, ordered.size());
            int to = Math.min(from + size, ordered.size());
            return new PageSlice(page, size, ordered.size(), ordered.subList(from, to));
        }
    }

    record Item(int id, String name) {}
    record PageSlice(int page, int size, int totalElements, List<Item> items) {}
}
