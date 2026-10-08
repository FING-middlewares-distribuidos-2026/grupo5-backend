package com.twitter.api.controller.rest;

import com.twitter.api.business.logic.error.ErrorServiceException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ErrorServiceException.class)
    ResponseEntity<ApiErrorResponse> handleService(ErrorServiceException exception,
                                                   HttpServletRequest request) {
        return response(exception.getStatus(), exception.getCode(), exception.getMessage(), request, null);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException exception,
                                                       HttpServletRequest request) {
        List<ApiErrorResponse.FieldErrorResponse> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new ApiErrorResponse.FieldErrorResponse(error.getField(),
                        error.getCode() == null ? "invalid" : error.getCode().toLowerCase(),
                        error.getDefaultMessage()))
                .toList();
        return response(HttpStatus.BAD_REQUEST, "validation_error",
                "La solicitud contiene datos inválidos.", request, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiErrorResponse> handleUnreadable(HttpMessageNotReadableException exception,
                                                       HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, "invalid_json", "El cuerpo JSON no es válido.", request, null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ApiErrorResponse> handleConflict(DataIntegrityViolationException exception,
                                                     HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, "data_conflict",
                "La operación entra en conflicto con datos existentes.", request, null);
    }

    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    ResponseEntity<ApiErrorResponse> handleLargeFile(Exception exception, HttpServletRequest request) {
        return response(HttpStatus.PAYLOAD_TOO_LARGE, "file_too_large",
                "El archivo supera el tamaño permitido.", request, null);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> handleUnexpected(Exception exception, HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), exception);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "internal_error",
                "Ocurrió un error interno.", request, null);
    }

    private ResponseEntity<ApiErrorResponse> response(HttpStatus status, String code, String message,
                                                      HttpServletRequest request,
                                                      List<ApiErrorResponse.FieldErrorResponse> errors) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(
                Instant.now(), status.value(), code, message, request.getRequestURI(), errors));
    }
}
