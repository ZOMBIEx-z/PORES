package com.pores.airline.view;

import com.pores.airline.domain.AircraftModel;
import com.pores.airline.domain.AircraftType;

public record AircraftModelView(
        Long id,
        Long manufacturerId,
        String manufacturerName,
        String modelName,
        AircraftType aircraftType,
        int passengerCapacity,
        double cargoCapacityTons,
        int flightRangeKm,
        double fuelConsumptionLph,
        int cruiseSpeedKmh
) {
    public static AircraftModelView fromDomain(AircraftModel model) {
        return new AircraftModelView(
                model.getId(),
                model.getManufacturerId(),
                model.getManufacturerName(),
                model.getModelName(),
                model.getAircraftType(),
                model.getPassengerCapacity(),
                model.getCargoCapacityTons(),
                model.getFlightRangeKm(),
                model.getFuelConsumptionLph(),
                model.getCruiseSpeedKmh()
        );
    }
}
