package com.pores.airline.view;

import java.util.List;

public record FleetSummaryView(
        AirlineView airline,
        boolean activeOnly,
        int totalAircraftCount,
        int activeAircraftCount,
        int totalPassengerCapacity,
        double totalCargoCapacityTons,
        double averageFlightRangeKm,
        double averageFuelConsumptionLph,
        List<AircraftTypeBreakdownView> breakdownByType,
        List<AircraftView> fleet
) {
}
