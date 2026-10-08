package com.twitter.api.controller.rest;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path,
        List<FieldErrorResponse> errors
) {
    public record FieldErrorResponse(String field, String code, String message) {
    }
}
