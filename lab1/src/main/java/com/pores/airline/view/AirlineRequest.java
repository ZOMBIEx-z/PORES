package com.pores.airline.view;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AirlineRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(min = 2, max = 3) String iataCode,
        @NotBlank @Size(max = 80) String country,
        @Min(1900) @Max(2100) int foundedYear,
        @NotBlank @Size(max = 100) String hubAirport
) {
}
