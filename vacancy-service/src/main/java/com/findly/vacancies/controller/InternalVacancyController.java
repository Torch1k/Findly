package com.findly.vacancies.controller;

import com.findly.vacancies.dto.VacancyExistsResponse;
import com.findly.vacancies.service.VacancyService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Internal endpoints used by other Findly services.
 */
@RestController
@RequestMapping("/api/internal/vacancies")
public class InternalVacancyController {

    private final VacancyService vacancyService;

    public InternalVacancyController(VacancyService vacancyService) {
        this.vacancyService = vacancyService;
    }

    @GetMapping("/{id}/exists")
    public VacancyExistsResponse checkVacancy(@PathVariable String id) {
        return new VacancyExistsResponse(id, vacancyService.vacancyExists(id));
    }
}
