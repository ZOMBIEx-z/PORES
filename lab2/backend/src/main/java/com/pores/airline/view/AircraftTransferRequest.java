package com.pores.airline.view;

import jakarta.validation.constraints.NotNull;

public record AircraftTransferRequest(
        @NotNull Long targetAirlineId
) {
}
