package com.findly.candidates.dto;

/**
 * Result of removing a vacancy link from its candidates.
 */
public record DetachCandidatesResponse(String vacancyId, int detachedCount) {
}
