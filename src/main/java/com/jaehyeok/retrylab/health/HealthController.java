package com.jaehyeok.retrylab.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public HealthCheckResponse healthCheck(){

        HealthCheckResponse response = new HealthCheckResponse("UP","retry-lab", LocalDateTime.now());

        return response;
    }
}
