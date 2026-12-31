package vn.springboot.login.identity.account;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

class RegistrationValidationTest {
    @Test
    void acceptsNormalizedValidRequest() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var request = new RegistrationRequest(" Alice@Example.Test ", " Alice ", "long passphrase");
            assertThat(factory.getValidator().validate(request)).isEmpty();
            assertThat(request.email()).isEqualTo("alice@example.test");
            assertThat(request.username()).isEqualTo("alice");
        }
    }

    @Test
    void rejectsMissingOrMalformedFieldsWithoutExposingPassword() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var request = new RegistrationRequest("bad-email", "  ", "  ");
            assertThat(validator.validate(request)).extracting(v -> v.getPropertyPath().toString())
                    .contains("email", "username", "password");
            assertThat(request.toString()).doesNotContain("bad-email");
        }
    }
}
