package com.findly.vacancies.exception;

public class VacancyNotFoundException extends RuntimeException {

    public VacancyNotFoundException(String id) {
        super("Вакансия с ID " + id + " не найдена");
    }
}
