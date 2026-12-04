package com.findly.vacancies.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

/**
 * Data received when a client creates or edits a vacancy.
 */
public record VacancyRequest(
        @NotBlank(message = "Название вакансии обязательно")
        String title,

        @NotBlank(message = "Специализация обязательна")
        String specialization,

        @NotBlank(message = "Описание вакансии обязательно")
        String description,

        @NotEmpty(message = "Укажите хотя бы один требуемый навык")
        List<@NotBlank(message = "Навык не может быть пустым") String> skills,

        @Min(value = 0, message = "Минимальный опыт не может быть отрицательным")
        int minExperienceYears,

        @NotBlank(message = "Требуемый уровень обязателен")
        @Pattern(regexp = "Junior|Middle|Senior", message = "Уровень должен быть Junior, Middle или Senior")
        String requiredLevel
) {
}
