package com.example.gestioncours.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<Map<String, String>> erreur(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "error", message,
                "timestamp", LocalDateTime.now().toString()));
    }

    @ExceptionHandler(CoursNotFoundException.class)
    public ResponseEntity<Map<String, String>> nonTrouve(CoursNotFoundException e) {
        return erreur(HttpStatus.NOT_FOUND, "Cours non trouvé");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> jsonInvalide(HttpMessageNotReadableException e) {
        return erreur(HttpStatus.BAD_REQUEST, "JSON invalide");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validation(MethodArgumentNotValidException e) {
        String detail = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " : " + f.getDefaultMessage())
                .findFirst().orElse("Données invalides");
        return erreur(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler({IllegalArgumentException.class, ClassCastException.class})
    public ResponseEntity<Map<String, String>> donneesInvalides(Exception e) {
        return erreur(HttpStatus.BAD_REQUEST, "Données invalides : " + e.getMessage());
    }
}