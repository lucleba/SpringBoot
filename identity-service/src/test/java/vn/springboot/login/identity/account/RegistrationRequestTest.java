package vn.springboot.login.identity.account;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class RegistrationRequestTest {
    @Test
    void mapsThePublicFieldsAndPreservesThePasswordExactly() {
        var payload = """
                {"email":" A@Example.Test ","username":" Alice ","password":" secret with spaces "}
                """;
        var request = JsonMapper.builder().build().readValue(payload, RegistrationRequest.class);

        assertThat(request.email()).isEqualTo("a@example.test");
        assertThat(request.username()).isEqualTo("alice");
        assertThat(request.password()).isEqualTo(" secret with spaces ");
        assertThat(request.toString()).doesNotContain("secret", "alice", "example");
    }
}
