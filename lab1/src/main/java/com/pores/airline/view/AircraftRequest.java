package com.pores.airline.view;

import com.pores.airline.domain.AircraftStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AircraftRequest(
        @NotNull Long airlineId,
        @NotNull Long modelId,
        @NotBlank @Size(max = 30) String registrationNumber,
        @Min(1950) @Max(2100) int manufactureYear,
        @NotNull AircraftStatus status,
        @Min(0) int flightHours,
        @Min(0) Integer businessSeats,
        @Min(0) Integer maxPalletCount,
        Boolean shortRunwayCapable
) {
}
