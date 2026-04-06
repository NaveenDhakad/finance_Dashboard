package com.finance.dashboard.exceptions;

import com.finance.dashboard.dtos.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IdNotFoundException.class)
    public ResponseEntity<ApiResponse<String>> handleIdNotFoundException(IdNotFoundException exception) {
        logger.warn("IdNotFoundException: {}", exception.getMessage());
        ApiResponse<String> res = ApiResponse.failure(exception.getMessage(), "Failure", HttpStatus.NOT_FOUND.value());
        return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(NoRecordAvailableException.class)
    public ResponseEntity<ApiResponse<String>> handleNoRecordAvailableException(NoRecordAvailableException exception) {
        logger.warn("NoRecordAvailableException: {}", exception.getMessage());
        ApiResponse<String> res = ApiResponse.failure(exception.getMessage(), "Data", HttpStatus.NOT_FOUND.value());
        return new ResponseEntity<>(res, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidFieldPassedException.class)
    public ResponseEntity<ApiResponse<String>> handleInvalidFieldPassedException(InvalidFieldPassedException exception) {
        logger.warn("InvalidFieldPassedException: {}", exception.getMessage());
        ApiResponse<String> res = ApiResponse.failure(exception.getMessage(), "Field is invalid", HttpStatus.BAD_REQUEST.value());
        return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<String>> handleDuplicateResourceException(DuplicateResourceException exception) {
        logger.warn("DuplicateResourceException: {}", exception.getMessage());
        ApiResponse<String> res = ApiResponse.failure(exception.getMessage(), "Conflict", HttpStatus.CONFLICT.value());
        return new ResponseEntity<>(res, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(UnauthorizedAccessException.class)
    public ResponseEntity<ApiResponse<String>> handleUnauthorizedAccessException(UnauthorizedAccessException exception) {
        logger.warn("UnauthorizedAccessException: {}", exception.getMessage());
        ApiResponse<String> res = ApiResponse.failure(exception.getMessage(), "Unauthorized", HttpStatus.FORBIDDEN.value());
        return new ResponseEntity<>(res, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(MethodArgumentNotValidException exception) {
        logger.warn("Validation failed: {}", exception.getMessage());
        Map<String, String> errors = new HashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }
        ApiResponse<Map<String, String>> res = ApiResponse.failure("Validation failed", errors, HttpStatus.BAD_REQUEST.value());
        return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<String>> handleBadCredentialsException(BadCredentialsException exception) {
        logger.warn("BadCredentialsException: {}", exception.getMessage());
        ApiResponse<String> res = ApiResponse.failure("Invalid username or password", "Failure", HttpStatus.UNAUTHORIZED.value());
        return new ResponseEntity<>(res, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiResponse<String>> handleDisabledException(DisabledException exception) {
        logger.warn("DisabledException: {}", exception.getMessage());
        ApiResponse<String> res = ApiResponse.failure("User account is inactive", "Failure", HttpStatus.UNAUTHORIZED.value());
        return new ResponseEntity<>(res, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<String>> handleAccessDeniedException(AccessDeniedException exception) {
        logger.warn("AccessDeniedException: {}", exception.getMessage());
        ApiResponse<String> res = ApiResponse.failure("You do not have permission to perform this action", "Forbidden", HttpStatus.FORBIDDEN.value());
        return new ResponseEntity<>(res, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGenericException(Exception exception) {
        logger.error("Unhandled exception: {}", exception.getMessage(), exception);
        ApiResponse<String> res = ApiResponse.failure("An unexpected error occurred", "Internal Server Error", HttpStatus.INTERNAL_SERVER_ERROR.value());
        return new ResponseEntity<>(res, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
