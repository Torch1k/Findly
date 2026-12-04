package com.findly.vacancies.dto;

import java.util.List;

/**
 * Data returned to a client after reading or saving a vacancy.
 */
public record VacancyResponse(
        String id,
        String title,
        String specialization,
        String description,
        List<String> skills,
        int minExperienceYears,
        String requiredLevel
) {
}
