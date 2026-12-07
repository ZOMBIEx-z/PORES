package com.pores.airline.view;

import com.pores.airline.domain.AircraftType;

public record AircraftTypeBreakdownView(
        AircraftType aircraftType,
        int count,
        int totalPassengerCapacity,
        double totalCargoCapacityTons
) {
}
