package com.findly.candidates.exception;

public class DuplicateCandidateEmailException extends RuntimeException {

    public DuplicateCandidateEmailException(String email) {
        super("Кандидат с email " + email + " уже существует");
    }
}
