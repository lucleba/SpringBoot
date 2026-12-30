package vn.springboot.login.bff.operations;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LivenessController {
    @GetMapping("/livez")
    Liveness liveness() {
        return new Liveness("UP");
    }

    record Liveness(String status) {}
}
