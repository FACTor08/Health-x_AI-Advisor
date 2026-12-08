package com.FACTor.Health_X.AI_Companion.logic;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleException(Exception e) {
        log.error("AI call failed", e);
        Throwable cause = e.getCause();
        if (cause instanceof com.google.genai.errors.ApiException api) {
            int code = api.code();
            if (code == 503 || code == 429) {
                return ResponseEntity.status(503)
                        .body("The assistant is busy right now. Please try again in a moment.");
            }
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());


    }
}