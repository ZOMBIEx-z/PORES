package com.pores.airline.view;

import com.pores.airline.domain.AircraftType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AircraftModelRequest(
        @NotNull Long manufacturerId,
        @NotBlank @Size(max = 120) String modelName,
        @NotNull AircraftType aircraftType,
        @Min(0) int passengerCapacity,
        @DecimalMin("0.0") double cargoCapacityTons,
        @Positive int flightRangeKm,
        @Positive double fuelConsumptionLph,
        @Positive int cruiseSpeedKmh
) {
}
