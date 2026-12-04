package com.findly.candidates.exception;

public class CandidateNotFoundException extends RuntimeException {

    public CandidateNotFoundException(String id) {
        super("Кандидат с ID " + id + " не найден");
    }
}
