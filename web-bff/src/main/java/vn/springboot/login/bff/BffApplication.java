package vn.springboot.login.bff;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import vn.springboot.login.bff.config.UpstreamProperties;

@SpringBootApplication
@EnableConfigurationProperties(UpstreamProperties.class)
public class BffApplication {
    public static void main(String[] args) {
        SpringApplication.run(BffApplication.class, args);
    }
}
