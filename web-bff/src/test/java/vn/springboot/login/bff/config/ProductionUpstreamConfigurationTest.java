package vn.springboot.login.bff.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class ProductionUpstreamConfigurationTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer())
            .withUserConfiguration(UpstreamPropertiesTest.BindingConfiguration.class, ProductionUpstreamConfiguration.class)
            .withPropertyValues("spring.profiles.active=prod");

    @Test
    void requiresExplicitUpstreamOriginsInProduction() {
        runner.run(context -> assertThat(context).hasFailed());
    }

    @Test
    void rejectsPlainHttpInProduction() {
        runner.withPropertyValues(
                "IDENTITY_ORIGIN=http://identity.example.test",
                "SAMPLE_SERVICE_ORIGIN=https://sample.example.test")
                .run(context -> assertThat(context.getStartupFailure())
                        .hasRootCauseMessage("Production upstream origins must use HTTPS"));
    }

    @Test
    void acceptsExplicitHttpsOriginsAndAppliesCookiePolicy() {
        runner.withPropertyValues(
                "IDENTITY_ORIGIN=https://identity.example.test",
                "SAMPLE_SERVICE_ORIGIN=https://sample.example.test")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getEnvironment().getProperty("server.servlet.session.cookie.secure"))
                            .isEqualTo("true");
                });
    }
}
