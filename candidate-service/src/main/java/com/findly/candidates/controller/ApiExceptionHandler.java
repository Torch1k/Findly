package com.findly.candidates.controller;

import com.findly.candidates.dto.ApiError;
import com.findly.candidates.exception.CandidateNotFoundException;
import com.findly.candidates.exception.DuplicateCandidateEmailException;
import com.findly.candidates.exception.RemoteVacancyServiceException;
import com.findly.candidates.exception.VacancyReferenceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Converts common errors into short and understandable HTTP responses.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(CandidateNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(CandidateNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(DuplicateCandidateEmailException.class)
    public ResponseEntity<ApiError> handleDuplicateEmail(
            DuplicateCandidateEmailException exception
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(VacancyReferenceNotFoundException.class)
    public ResponseEntity<ApiError> handleVacancyNotFound(
            VacancyReferenceNotFoundException exception
    ) {
        return ResponseEntity.badRequest().body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(RemoteVacancyServiceException.class)
    public ResponseEntity<ApiError> handleVacancyServiceUnavailable(
            RemoteVacancyServiceException exception
    ) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException exception
    ) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(FieldError::getDefaultMessage)
                .orElse("Проверьте введённые данные");

        return ResponseEntity.badRequest().body(new ApiError(message));
    }
}
