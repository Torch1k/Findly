package com.findly.vacancies.controller;

import com.findly.vacancies.dto.ApiError;
import com.findly.vacancies.exception.RemoteCandidateServiceException;
import com.findly.vacancies.exception.VacancyNotFoundException;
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

    @ExceptionHandler(VacancyNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(VacancyNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(exception.getMessage()));
    }

    @ExceptionHandler(RemoteCandidateServiceException.class)
    public ResponseEntity<ApiError> handleCandidateServiceUnavailable(
            RemoteCandidateServiceException exception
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
