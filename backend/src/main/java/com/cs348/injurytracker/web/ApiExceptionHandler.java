package com.cs348.injurytracker.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// turns validation and database errors into JSON the form can display
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> onValidationFailure(
            MethodArgumentNotValidException exception) {

        List<String> messages = exception.getBindingResult().getAllErrors().stream()
                .map(error -> error.getDefaultMessage() == null
                        ? "Invalid value" : error.getDefaultMessage())
                .distinct()
                .toList();

        return body(HttpStatus.BAD_REQUEST, "Validation failed",
                messages.isEmpty() ? List.of("That injury is not valid.") : messages);
    }

    // foreign key problems come through here
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> onConstraintViolation(
            DataIntegrityViolationException exception) {
        return body(HttpStatus.CONFLICT, "The database rejected this change",
                List.of(exception.getMostSpecificCause().getMessage()));
    }

    // a failed CHECK constraint comes back as SQL state HY000, which Spring can't
    // categorise, so it would be a 500 without this
    @ExceptionHandler(UncategorizedSQLException.class)
    public ResponseEntity<Map<String, Object>> onSqlError(UncategorizedSQLException exception) {
        return body(HttpStatus.CONFLICT, "The database rejected this change",
                List.of(exception.getMostSpecificCause().getMessage()));
    }

    private ResponseEntity<Map<String, Object>> body(
            HttpStatus status, String message, List<String> details) {

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("status", status.value());
        payload.put("message", message);
        payload.put("details", details);
        return ResponseEntity.status(status).body(payload);
    }
}
