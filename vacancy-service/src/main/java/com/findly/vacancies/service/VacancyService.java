package com.findly.vacancies.service;

import com.findly.vacancies.client.CandidateServiceClient;
import com.findly.vacancies.client.NotificationClient;
import com.findly.vacancies.dto.CandidateSummaryResponse;
import com.findly.vacancies.dto.VacancyRequest;
import com.findly.vacancies.dto.VacancyResponse;
import com.findly.vacancies.exception.VacancyNotFoundException;
import com.findly.vacancies.model.Vacancy;
import com.findly.vacancies.repository.VacancyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Contains the rules for creating, reading, editing and deleting vacancies.
 */
@Service
public class VacancyService {

    private final VacancyRepository vacancyRepository;
    private final NotificationClient notificationClient;
    private final CandidateServiceClient candidateServiceClient;

    public VacancyService(
            VacancyRepository vacancyRepository,
            NotificationClient notificationClient,
            CandidateServiceClient candidateServiceClient
    ) {
        this.vacancyRepository = vacancyRepository;
        this.notificationClient = notificationClient;
        this.candidateServiceClient = candidateServiceClient;
    }

    @Transactional(readOnly = true)
    public List<VacancyResponse> getAllVacancies() {
        return vacancyRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public VacancyResponse getVacancyById(String id) {
        return toResponse(findVacancy(id));
    }

    @Transactional(readOnly = true)
    public boolean vacancyExists(String id) {
        return vacancyRepository.existsById(id);
    }

    @Transactional
    public VacancyResponse createVacancy(VacancyRequest request) {
        Vacancy vacancy = new Vacancy();
        vacancy.setId(UUID.randomUUID().toString());
        applyRequest(vacancy, request);

        VacancyResponse created = toResponse(vacancyRepository.save(vacancy));
        notificationClient.send(
                "VACANCY_CREATED",
                "Создана вакансия: " + created.title() + " (ID: " + created.id() + ")"
        );
        return created;
    }

    @Transactional
    public VacancyResponse updateVacancy(String id, VacancyRequest request) {
        Vacancy vacancy = findVacancy(id);
        applyRequest(vacancy, request);

        VacancyResponse updated = toResponse(vacancyRepository.save(vacancy));
        notificationClient.send(
                "VACANCY_UPDATED",
                "Обновлена вакансия: " + updated.title() + " (ID: " + updated.id() + ")"
        );
        return updated;
    }

    @Transactional
    public void deleteVacancy(String id) {
        Vacancy vacancy = findVacancy(id);

        // First remove links from Candidates Service, then delete the vacancy.
        int detachedCount = candidateServiceClient.detachCandidatesFromVacancy(id);
        String title = vacancy.getTitle();
        vacancyRepository.delete(vacancy);

        notificationClient.send(
                "VACANCY_DELETED",
                "Удалена вакансия: " + title + " (ID: " + id
                        + "); отвязано кандидатов: " + detachedCount
        );
    }

    @Transactional(readOnly = true)
    public List<CandidateSummaryResponse> getCandidatesForVacancy(String id) {
        findVacancy(id);
        return candidateServiceClient.getCandidatesByVacancy(id);
    }

    private Vacancy findVacancy(String id) {
        return vacancyRepository.findById(id)
                .orElseThrow(() -> new VacancyNotFoundException(id));
    }

    private void applyRequest(Vacancy vacancy, VacancyRequest request) {
        vacancy.setTitle(request.title().trim());
        vacancy.setSpecialization(request.specialization().trim());
        vacancy.setDescription(request.description().trim());
        vacancy.setSkills(request.skills().stream()
                .map(String::trim)
                .filter(skill -> !skill.isEmpty())
                .distinct()
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll));
        vacancy.setMinExperienceYears(request.minExperienceYears());
        vacancy.setRequiredLevel(request.requiredLevel().trim());
    }

    private VacancyResponse toResponse(Vacancy vacancy) {
        return new VacancyResponse(
                vacancy.getId(),
                vacancy.getTitle(),
                vacancy.getSpecialization(),
                vacancy.getDescription(),
                List.copyOf(vacancy.getSkills()),
                vacancy.getMinExperienceYears(),
                vacancy.getRequiredLevel()
        );
    }
}
