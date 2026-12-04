package com.findly.candidates.exception;

public class RemoteVacancyServiceException extends RuntimeException {

    public RemoteVacancyServiceException(Throwable cause) {
        super("Сервис вакансий сейчас недоступен. Не удалось проверить vacancyId", cause);
    }
}
