package com.pores.airline.view;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ErrorView(
        Instant timestamp,
        int status,
        String error,
        String message,
        List<String> details,
        Map<String, String> fieldErrors
) {
    public ErrorView(Instant timestamp, int status, String error, String message, List<String> details) {
        this(timestamp, status, error, message, details, Map.of());
    }
}
