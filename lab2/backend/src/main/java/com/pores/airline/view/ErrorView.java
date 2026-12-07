package com.pores.airline.view;

import java.time.Instant;
import java.util.List;

public record ErrorView(
        Instant timestamp,
        int status,
        String error,
        String message,
        List<String> details
) {
}
