package com.findly.candidates.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

import java.util.List;

/**
 * Data received when a client creates or edits a candidate.
 */
public record CandidateRequest(
        @NotBlank(message = "Имя и фамилия обязательны")
        String fullName,

        @NotBlank(message = "Специализация обязательна")
        String specialization,

        @Min(value = 0, message = "Опыт работы не может быть отрицательным")
        int experienceYears,

        @NotBlank(message = "Уровень обязателен")
        @Pattern(regexp = "Junior|Middle|Senior", message = "Уровень должен быть Junior, Middle или Senior")
        String level,

        @NotEmpty(message = "Укажите хотя бы один навык")
        List<@NotBlank(message = "Навык не может быть пустым") String> skills,

        @NotBlank(message = "Email обязателен")
        @Email(message = "Укажите корректный email")
        String email,

        @NotBlank(message = "Телефон обязателен")
        @Pattern(regexp = "^[+0-9()\\- ]{7,20}$", message = "Укажите корректный номер телефона")
        String phone,

        String about,

        String vacancyId
) {
}
