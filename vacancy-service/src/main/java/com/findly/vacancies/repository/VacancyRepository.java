package com.findly.vacancies.repository;

import com.findly.vacancies.model.Vacancy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VacancyRepository extends JpaRepository<Vacancy, String> {
}
