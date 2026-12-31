package vn.springboot.login.identity.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Locale;

record RegistrationRequest(
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 64) String username,
        @NotBlank String password) {
    RegistrationRequest {
        email = normalize(email);
        username = normalize(username);
    }

    private static String normalize(String value) {
        return value == null ? null : value.strip().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "RegistrationRequest[redacted]";
    }
}
