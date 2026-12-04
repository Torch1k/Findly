package com.findly.candidates.controller;

import com.findly.candidates.dto.CandidateSummaryResponse;
import com.findly.candidates.dto.DetachCandidatesResponse;
import com.findly.candidates.service.CandidateService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Internal endpoints used by other Findly services.
 */
@RestController
@RequestMapping("/api/internal/candidates")
public class InternalCandidateController {

    private final CandidateService candidateService;

    public InternalCandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping("/by-vacancy/{vacancyId}")
    public List<CandidateSummaryResponse> getCandidatesByVacancy(
            @PathVariable String vacancyId
    ) {
        return candidateService.getCandidatesByVacancyId(vacancyId);
    }

    @DeleteMapping("/vacancy/{vacancyId}")
    public DetachCandidatesResponse detachCandidatesFromVacancy(
            @PathVariable String vacancyId
    ) {
        return candidateService.detachCandidatesFromVacancy(vacancyId);
    }
}
