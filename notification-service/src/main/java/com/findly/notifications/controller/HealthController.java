package com.findly.notifications.controller;

import com.findly.notifications.dto.HealthResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications/health")
public class HealthController {

    @GetMapping
    public HealthResponse checkHealth() {
        return new HealthResponse("UP", "notification-service");
    }
}
