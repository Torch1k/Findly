package com.findly.candidates.dto;

/**
 * Data returned by the health-check endpoint.
 */
public record HealthResponse(String status, String service) {
}
