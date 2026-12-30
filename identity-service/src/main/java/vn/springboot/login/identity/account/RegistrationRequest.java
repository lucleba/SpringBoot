package vn.springboot.login.identity.account;

import java.util.Locale;

record RegistrationRequest(String email, String username, String password) {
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
