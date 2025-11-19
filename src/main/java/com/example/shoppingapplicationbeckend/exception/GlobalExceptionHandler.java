package com.example.shoppingapplicationbeckend.exception;

import com.example.shoppingapplicationbeckend.dto.ApiResponse;
import com.example.shoppingapplicationbeckend.util.JsonViewSupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final JsonViewSupport jsonViewSupport;

    @Autowired
    public GlobalExceptionHandler(JsonViewSupport jsonViewSupport) {
        this.jsonViewSupport = jsonViewSupport;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        String details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + safeDefault(fe))
                .collect(Collectors.joining(", "));
        return jsonViewSupport.respond(HttpStatus.BAD_REQUEST,
                ApiResponse.error("Validation failed", details));
    }

    private static String safeDefault(FieldError fe) {
        String msg = fe.getDefaultMessage();
        return msg == null ? "invalid" : msg;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<?> handleConstraintViolation(ConstraintViolationException ex) {
        String details = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        return jsonViewSupport.respond(HttpStatus.BAD_REQUEST,
                ApiResponse.error("Validation failed", details));
    }

    @ExceptionHandler({ MissingServletRequestParameterException.class, HttpMessageNotReadableException.class, IllegalArgumentException.class })
    public ResponseEntity<?> handleBadRequest(Exception ex) {
        return jsonViewSupport.respond(HttpStatus.BAD_REQUEST,
                ApiResponse.error("Bad request", ex.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<?> handleNotFound(NoSuchElementException ex) {
        return jsonViewSupport.respond(HttpStatus.NOT_FOUND,
                ApiResponse.error("Not found", ex.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied(AccessDeniedException ex) {
        return jsonViewSupport.respond(HttpStatus.FORBIDDEN,
                ApiResponse.error("Access denied", ex.getMessage()));
    }

    @ExceptionHandler(NotEnoughInventoryException.class)
    public ResponseEntity<?> handleInventory(NotEnoughInventoryException ex) {
        return jsonViewSupport.respond(HttpStatus.BAD_REQUEST,
                ApiResponse.error("Inventory error", ex.getMessage()));
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<?> handleApiException(ApiException ex) {
        String err = ex.getError() == null ? ex.getMessage() : ex.getError();
        return jsonViewSupport.respond(ex.getStatus(),
                ApiResponse.error(ex.getMessage(), err));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntime(RuntimeException ex) {
        return jsonViewSupport.respond(HttpStatus.BAD_REQUEST,
                ApiResponse.error("error", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception ex) {
        return jsonViewSupport.respond(HttpStatus.INTERNAL_SERVER_ERROR,
                ApiResponse.error("error", ex.getMessage()));
    }
}
