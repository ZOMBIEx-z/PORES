package com.pores.airline.view;

import com.pores.airline.domain.AircraftStatus;
import jakarta.validation.constraints.NotNull;

public record AircraftStatusUpdateRequest(
        @NotNull AircraftStatus status
) {
}
