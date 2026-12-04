package com.findly.candidates.service;

import com.findly.candidates.dto.CandidateRequest;
import com.findly.candidates.dto.CandidateResponse;
import com.findly.candidates.exception.CandidateNotFoundException;
import com.findly.candidates.exception.DuplicateCandidateEmailException;
import com.findly.candidates.model.Candidate;
import com.findly.candidates.repository.CandidateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Contains the rules for creating, reading, editing and deleting candidates.
 */
@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;

    public CandidateService(CandidateRepository candidateRepository) {
        this.candidateRepository = candidateRepository;
    }

    @Transactional(readOnly = true)
    public List<CandidateResponse> getAllCandidates() {
        return candidateRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidateResponse getCandidateById(String id) {
        Candidate candidate = findCandidate(id);
        return toResponse(candidate);
    }

    @Transactional(readOnly = true)
    public List<CandidateResponse> searchCandidates(String query) {
        if (query == null || query.isBlank()) {
            return getAllCandidates();
        }

        return candidateRepository.searchByText(query.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CandidateResponse createCandidate(CandidateRequest request) {
        String email = request.email().trim();

        if (candidateRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateCandidateEmailException(email);
        }

        Candidate candidate = new Candidate();
        candidate.setId(UUID.randomUUID().toString());
        applyRequest(candidate, request);

        return toResponse(candidateRepository.save(candidate));
    }

    @Transactional
    public CandidateResponse updateCandidate(String id, CandidateRequest request) {
        Candidate candidate = findCandidate(id);
        String email = request.email().trim();

        if (candidateRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateCandidateEmailException(email);
        }

        applyRequest(candidate, request);
        return toResponse(candidateRepository.save(candidate));
    }

    @Transactional
    public void deleteCandidate(String id) {
        Candidate candidate = findCandidate(id);
        candidateRepository.delete(candidate);
    }

    private Candidate findCandidate(String id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new CandidateNotFoundException(id));
    }

    private void applyRequest(Candidate candidate, CandidateRequest request) {
        candidate.setFullName(request.fullName().trim());
        candidate.setSpecialization(request.specialization().trim());
        candidate.setExperienceYears(request.experienceYears());
        candidate.setLevel(request.level().trim());
        candidate.setSkills(request.skills().stream()
                .map(String::trim)
                .filter(skill -> !skill.isEmpty())
                .distinct()
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll));
        candidate.setEmail(request.email().trim());
        candidate.setPhone(request.phone().trim());
        candidate.setAbout(request.about() == null ? null : request.about().trim());
        candidate.setVacancyId(
                request.vacancyId() == null || request.vacancyId().isBlank()
                        ? null
                        : request.vacancyId().trim()
        );
    }

    private CandidateResponse toResponse(Candidate candidate) {
        return new CandidateResponse(
                candidate.getId(),
                candidate.getFullName(),
                candidate.getSpecialization(),
                candidate.getExperienceYears(),
                candidate.getLevel(),
                List.copyOf(candidate.getSkills()),
                candidate.getEmail(),
                candidate.getPhone(),
                candidate.getAbout(),
                candidate.getVacancyId()
        );
    }
}
