package com.aoop.project.exception;

import com.mongodb.MongoException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handle(Exception ex, HttpServletRequest request) {
        HttpStatus status;
        String message;
        HttpHeaders headers = new HttpHeaders();
        if (ex instanceof MethodArgumentNotValidException invalid) {
            status = BAD_REQUEST;
            message = invalid.getBindingResult().getFieldErrors().stream()
                    .map(e -> e.getField() + " " + e.getDefaultMessage()).collect(Collectors.joining(", "));
        } else if (ex instanceof HttpMessageNotReadableException) {
            status = BAD_REQUEST;
            message = "Invalid JSON, date, field name or field type";
        } else if (ex instanceof ResponseStatusException failure) {
            status = HttpStatus.valueOf(failure.getStatusCode().value());
            message = failure.getReason() == null ? status.getReasonPhrase() : failure.getReason();
        } else if (ex instanceof org.springframework.web.ErrorResponse webError) {
            status = HttpStatus.valueOf(webError.getStatusCode().value());
            headers.putAll(webError.getHeaders());
            message = status.getReasonPhrase();
        } else if (ex instanceof AccessDeniedException) {
            status = FORBIDDEN;
            message = "Access denied";
        } else if (ex instanceof DuplicateKeyException || conflict(ex)) {
            status = CONFLICT;
            message = "Duplicate record or concurrent update";
        } else {
            status = INTERNAL_SERVER_ERROR;
            message = "An unexpected error occurred";
            LOG.error("Request failed with {}", ex.getClass().getName());
        }
        return new ResponseEntity<>(new ErrorResponse(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), message, request.getRequestURI()), headers, status);
    }

    private boolean conflict(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof MongoException mongo && (mongo.getCode() == 112 || mongo.getCode() == 11000
                    || mongo.hasErrorLabel(MongoException.TRANSIENT_TRANSACTION_ERROR_LABEL))) {
                return true;
            }
        }
        return false;
    }
}
