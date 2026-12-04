package com.findly.candidates.exception;

public class VacancyReferenceNotFoundException extends RuntimeException {

    public VacancyReferenceNotFoundException(String vacancyId) {
        super("Вакансия с ID " + vacancyId + " не найдена. Укажите существующую вакансию");
    }
}
