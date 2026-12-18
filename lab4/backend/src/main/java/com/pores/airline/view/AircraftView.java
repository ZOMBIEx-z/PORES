package com.pores.airline.view;

import com.pores.airline.domain.Aircraft;
import com.pores.airline.domain.AircraftStatus;
import com.pores.airline.domain.AircraftType;
import com.pores.airline.domain.CargoAircraft;
import com.pores.airline.domain.PassengerAircraft;
import com.pores.airline.domain.RegionalAircraft;

public record AircraftView(
        Long id,
        Long airlineId,
        String airlineName,
        Long modelId,
        String modelName,
        String manufacturerName,
        AircraftType aircraftType,
        String registrationNumber,
        int manufactureYear,
        AircraftStatus status,
        int flightHours,
        int passengerCapacity,
        double cargoCapacityTons,
        int flightRangeKm,
        double fuelConsumptionLph,
        int cruiseSpeedKmh,
        Integer businessSeats,
        Integer maxPalletCount,
        Boolean shortRunwayCapable,
        String specificationSummary
) {
    public static AircraftView fromDomain(Aircraft aircraft) {
        Integer businessSeats = aircraft instanceof PassengerAircraft p ? p.getBusinessSeats() : null;
        Integer maxPalletCount = aircraft instanceof CargoAircraft c ? c.getMaxPalletCount() : null;
        Boolean shortRunwayCapable = aircraft instanceof RegionalAircraft r ? r.getShortRunwayCapable() : null;

        return new AircraftView(
                aircraft.getId(),
                aircraft.getAirlineId(),
                aircraft.getAirlineName(),
                aircraft.getModelId(),
                aircraft.getModelName(),
                aircraft.getManufacturerName(),
                aircraft.getAircraftType(),
                aircraft.getRegistrationNumber(),
                aircraft.getManufactureYear(),
                aircraft.getStatus(),
                aircraft.getFlightHours(),
                aircraft.getPassengerCapacity(),
                aircraft.getCargoCapacityTons(),
                aircraft.getFlightRangeKm(),
                aircraft.getFuelConsumptionLph(),
                aircraft.getCruiseSpeedKmh(),
                businessSeats,
                maxPalletCount,
                shortRunwayCapable,
                aircraft.getSpecificationSummary()
        );
    }
}
