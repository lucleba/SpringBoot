package vn.springboot.login.bff.operations;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class LivenessController {
    @GetMapping("/livez")
    ResponseEntity<Liveness> liveness() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new Liveness("UP"));
    }

    record Liveness(String status) {}
}
