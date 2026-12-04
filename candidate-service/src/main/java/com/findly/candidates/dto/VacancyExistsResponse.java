package com.findly.candidates.dto;

/**
 * Response returned by Vacancies Service when another service checks an ID.
 */
public record VacancyExistsResponse(String id, boolean exists) {
}
