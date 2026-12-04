package com.findly.vacancies.exception;

public class RemoteCandidateServiceException extends RuntimeException {

    public RemoteCandidateServiceException(Throwable cause) {
        super("Сервис кандидатов сейчас недоступен. Операция с вакансией не выполнена", cause);
    }
}
