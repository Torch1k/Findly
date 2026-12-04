package com.findly.vacancies.dto;

/**
 * Small response used by other services to check a vacancy ID over HTTP.
 */
public record VacancyExistsResponse(String id, boolean exists) {
}
