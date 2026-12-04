package com.findly.candidates.dto;

import java.util.List;

/**
 * Data returned to a client after reading or saving a candidate.
 */
public record CandidateResponse(
        String id,
        String fullName,
        String specialization,
        int experienceYears,
        String level,
        List<String> skills,
        String email,
        String phone,
        String about,
        String vacancyId
) {
}
