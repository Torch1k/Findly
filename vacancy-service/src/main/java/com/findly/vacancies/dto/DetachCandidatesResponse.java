package com.findly.vacancies.dto;

/**
 * Result returned by Candidates Service after removing a vacancy link.
 */
public record DetachCandidatesResponse(String vacancyId, int detachedCount) {
}
