package exception;

import java.util.LinkedHashMap;

import java.util.Map;

import jakarta.validation.ConstraintViolationException;
import service.AuthService.DuplicateEmailException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);


    // =====================================================
    // BEAN VALIDATION
    // =====================================================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpServletRequest request) {

        Map<String, String> fields =
                new LinkedHashMap<>();

        for (FieldError fieldError :
                exception.getBindingResult().getFieldErrors()) {

            fields.putIfAbsent(
                    fieldError.getField(),
                    fieldError.getDefaultMessage()
            );
        }

        return build(
                HttpStatus.BAD_REQUEST,
                "Validation Error",
                "Validation failed",
                request.getRequestURI(),
                fields
        );
    }


    // =====================================================
    // CONSTRAINT VALIDATION
    // =====================================================

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request) {

        Map<String, String> fields =
                new LinkedHashMap<>();

        exception.getConstraintViolations()
                .forEach(violation ->
                        fields.put(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        )
                );

        return build(
                HttpStatus.BAD_REQUEST,
                "Validation Error",
                "Validation failed",
                request.getRequestURI(),
                fields
        );
    }


    // =====================================================
    // ILLEGAL ARGUMENT
    // =====================================================

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(
            IllegalArgumentException exception,
            HttpServletRequest request) {

        return build(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                safeMessage(
                        exception.getMessage(),
                        "Invalid request."
                ),
                request.getRequestURI(),
                null
        );
    }


    // =====================================================
    // RESOURCE NOT FOUND
    // =====================================================

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleResourceNotFound(
            ResourceNotFoundException exception,
            HttpServletRequest request) {

        return build(
                HttpStatus.NOT_FOUND,
                "Not Found",
                safeMessage(
                        exception.getMessage(),
                        "Resource not found."
                ),
                request.getRequestURI(),
                null
        );
    }


    // =====================================================
    // ACCESS DENIED
    // =====================================================

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(
            AccessDeniedException exception,
            HttpServletRequest request) {

        return build(
                HttpStatus.FORBIDDEN,
                "Forbidden",
                "Access denied.",
                request.getRequestURI(),
                null
        );
    }


    // =====================================================
    // AUTHENTICATION
    // =====================================================

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthentication(
            AuthenticationException exception,
            HttpServletRequest request) {

        return build(
                HttpStatus.UNAUTHORIZED,
                "Unauthorized",
                "Authentication is required.",
                request.getRequestURI(),
                null
        );
    }


    // =====================================================
    // DATABASE CONSTRAINT / INTEGRITY
    // =====================================================

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request) {

        log.warn(
                "Database integrity violation at {}: {}",
                request.getRequestURI(),
                exception.getClass().getSimpleName()
        );

        return build(
                HttpStatus.CONFLICT,
                "Conflict",
                "The request conflicts with existing data.",
                request.getRequestURI(),
                null
        );
    }


    // =====================================================
    // MALFORMED JSON
    // =====================================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpServletRequest request) {

        return build(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                "Request body is missing or contains invalid JSON.",
                request.getRequestURI(),
                null
        );
    }


    // =====================================================
    // UNEXPECTED SERVER ERROR
    // =====================================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleGenericException(
            Exception exception,
            HttpServletRequest request) {

        log.error(
                "Unhandled server exception at {}",
                request.getRequestURI(),
                exception
        );

        return build(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal Server Error",
                "An unexpected server error occurred. Please try again.",
                request.getRequestURI(),
                null
        );
    }


    // =====================================================
    // RESPONSE BUILDER
    // =====================================================

    private ResponseEntity<ApiErrorResponse> build(
            HttpStatus status,
            String error,
            String message,
            String path,
            Map<String, String> fields) {

        ApiErrorResponse response =
                new ApiErrorResponse(
                        status.value(),
                        error,
                        message,
                        path,
                        fields
                );

        return ResponseEntity
                .status(status)
                .body(response);
    }


    private String safeMessage(
            String message,
            String fallback) {

        if (message == null
                || message.isBlank()) {

            return fallback;
        }

        return message;
    }
    
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicateEmail(
            DuplicateEmailException ex,
            HttpServletRequest request) {

        return build(
                HttpStatus.CONFLICT,
                "Conflict",
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
    }
}