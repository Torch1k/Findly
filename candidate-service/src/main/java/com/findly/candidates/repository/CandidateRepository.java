package com.findly.candidates.repository;

import com.findly.candidates.model.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CandidateRepository extends JpaRepository<Candidate, String> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, String id);

    List<Candidate> findAllByVacancyId(String vacancyId);

    /**
     * Search by candidate name, specialization or any skill.
     */
    @Query("""
            SELECT DISTINCT candidate
            FROM Candidate candidate
            LEFT JOIN candidate.skills skill
            WHERE LOWER(candidate.fullName) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(candidate.specialization) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(skill) LIKE LOWER(CONCAT('%', :query, '%'))
            """)
    List<Candidate> searchByText(@Param("query") String query);
}
