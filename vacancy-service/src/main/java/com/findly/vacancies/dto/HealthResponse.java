package com.findly.vacancies.dto;

/**
 * Data returned by the health-check endpoint.
 */
public record HealthResponse(String status, String service) {
}
