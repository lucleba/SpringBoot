package vn.springboot.login.bff.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("prod")
class ProductionUpstreamConfiguration {
    ProductionUpstreamConfiguration(UpstreamProperties upstream) {
        if (!"https".equalsIgnoreCase(upstream.identityOrigin().getScheme())
                || !"https".equalsIgnoreCase(upstream.sampleOrigin().getScheme())) {
            throw new IllegalStateException("Production upstream origins must use HTTPS");
        }
    }
}
