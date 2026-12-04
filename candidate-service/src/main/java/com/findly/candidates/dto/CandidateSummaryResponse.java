package com.findly.candidates.dto;

import java.util.List;

/**
 * Limited candidate information returned to Vacancies Service.
 */
public record CandidateSummaryResponse(
        String id,
        String fullName,
        String specialization,
        int experienceYears,
        String level,
        List<String> skills,
        String email
) {
}
