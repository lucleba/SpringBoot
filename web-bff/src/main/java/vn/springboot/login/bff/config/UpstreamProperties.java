package vn.springboot.login.bff.config;

import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("login.upstream")
public record UpstreamProperties(
        URI identityOrigin,
        URI sampleOrigin,
        Duration connectTimeout,
        Duration readTimeout) {

    public UpstreamProperties {
        requireOrigin(identityOrigin, "identity-origin");
        requireOrigin(sampleOrigin, "sample-origin");
        requirePositive(connectTimeout, "connect-timeout");
        requirePositive(readTimeout, "read-timeout");
    }

    private static void requireOrigin(URI uri, String property) {
        if (uri == null || uri.getHost() == null || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null
                || !(uri.getPath().isEmpty() || "/".equals(uri.getPath()))
                || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
            throw new IllegalArgumentException(property + " must be an HTTP(S) origin");
        }
    }

    private static void requirePositive(Duration value, String property) {
        if (value == null || value.isNegative() || value.isZero()) {
            throw new IllegalArgumentException(property + " must be positive");
        }
    }
}
