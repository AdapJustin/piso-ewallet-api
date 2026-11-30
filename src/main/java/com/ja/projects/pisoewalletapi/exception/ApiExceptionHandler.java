package com.ja.projects.pisoewalletapi.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException exception) {
        if (exception.getStatus().is5xxServerError()) {
            log.error(
                "API error {}: {}",
                exception.getStatus().value(),
                exception.getMessage(),
                exception
            );
        } else {
            log.warn(
                "API error {}: {}",
                exception.getStatus().value(),
                exception.getMessage(),
                exception
            );
        }

        return ResponseEntity.status(exception.getStatus())
            .body(new ErrorResponse(exception.getStatus().value(), exception.getMessage()));
    }

    @Data
    @AllArgsConstructor
    public static class ErrorResponse {
        private int status;
        private String message;
    }
}
