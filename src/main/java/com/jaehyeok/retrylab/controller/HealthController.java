package com.jaehyeok.retrylab.controller;

import com.jaehyeok.retrylab.dto.HealthCheckResponse;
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
