package com.findly.vacancies.dto;

import java.util.List;

/**
 * Limited candidate information received from Candidates Service.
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
