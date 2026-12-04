package com.findly.vacancies.controller;

import com.findly.vacancies.dto.CandidateSummaryResponse;
import com.findly.vacancies.dto.VacancyRequest;
import com.findly.vacancies.dto.VacancyResponse;
import com.findly.vacancies.service.VacancyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Receives HTTP requests about vacancies.
 */
@RestController
@RequestMapping("/api/vacancies")
public class VacancyController {

    private final VacancyService vacancyService;

    public VacancyController(VacancyService vacancyService) {
        this.vacancyService = vacancyService;
    }

    @GetMapping
    public List<VacancyResponse> getAllVacancies() {
        return vacancyService.getAllVacancies();
    }

    @GetMapping("/{id}")
    public VacancyResponse getVacancyById(@PathVariable String id) {
        return vacancyService.getVacancyById(id);
    }

    @GetMapping("/{id}/candidates")
    public List<CandidateSummaryResponse> getCandidatesForVacancy(@PathVariable String id) {
        return vacancyService.getCandidatesForVacancy(id);
    }

    @PostMapping
    public ResponseEntity<VacancyResponse> createVacancy(
            @Valid @RequestBody VacancyRequest request
    ) {
        VacancyResponse created = vacancyService.createVacancy(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public VacancyResponse updateVacancy(
            @PathVariable String id,
            @Valid @RequestBody VacancyRequest request
    ) {
        return vacancyService.updateVacancy(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVacancy(@PathVariable String id) {
        vacancyService.deleteVacancy(id);
        return ResponseEntity.noContent().build();
    }
}
