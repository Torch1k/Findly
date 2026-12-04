package com.findly.candidates.controller;

import com.findly.candidates.dto.HealthResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HealthControllerTest {

    @Test
    void shouldReturnServiceStatus() {
        HealthController controller = new HealthController();

        HealthResponse response = controller.checkHealth();

        assertEquals("UP", response.status());
        assertEquals("candidate-service", response.service());
    }
}
