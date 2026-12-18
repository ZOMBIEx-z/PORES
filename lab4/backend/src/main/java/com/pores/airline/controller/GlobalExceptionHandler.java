package com.pores.airline.controller;

import com.pores.airline.service.BusinessValidationException;
import com.pores.airline.service.FieldValidationException;
import com.pores.airline.service.ResourceNotFoundException;
import com.pores.airline.view.ErrorView;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorView> handleNotFound(ResourceNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), List.of(), Map.of());
    }

    @ExceptionHandler(BusinessValidationException.class)
    public ResponseEntity<ErrorView> handleBusinessValidation(BusinessValidationException ex) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of(), Map.of());
    }

    @ExceptionHandler(FieldValidationException.class)
    public ResponseEntity<ErrorView> handleFieldValidation(FieldValidationException ex) {
        List<String> details = ex.getFieldErrors().entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .toList();
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), details, ex.getFieldErrors());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorView> handleBeanValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError err : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(err.getField(), err.getDefaultMessage());
        }
        List<String> details = fieldErrors.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .toList();
        return build(HttpStatus.BAD_REQUEST, "Ошибка валидации полей", details, fieldErrors);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorView> handleBadCredentials(BadCredentialsException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Неверный логин/email или пароль", List.of(), Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorView> handleAuthentication(AuthenticationException ex) {
        return build(HttpStatus.UNAUTHORIZED, "Ошибка аутентификации", List.of(), Map.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorView> handleAccessDenied(AccessDeniedException ex) {
        return build(HttpStatus.FORBIDDEN, ex.getMessage(), List.of(), Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorView> handleDataIntegrity(DataIntegrityViolationException ex) {
        return build(
                HttpStatus.CONFLICT,
                "Нарушение ограничения БД (дублирующее значение или запись используется в другой таблице)",
                List.of(),
                Map.of()
        );
    }

    private ResponseEntity<ErrorView> build(
            HttpStatus status,
            String message,
            List<String> details,
            Map<String, String> fieldErrors
    ) {
        return ResponseEntity.status(status).body(
                new ErrorView(Instant.now(), status.value(), status.getReasonPhrase(), message, details, fieldErrors)
        );
    }
}
