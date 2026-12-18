package com.pores.airline.domain;

public class AircraftModel {
    private Long id;
    private Long manufacturerId;
    private String manufacturerName;
    private String modelName;
    private AircraftType aircraftType;
    private int passengerCapacity;
    private double cargoCapacityTons;
    private int flightRangeKm;
    private double fuelConsumptionLph;
    private int cruiseSpeedKmh;

    public AircraftModel() {
    }

    public AircraftModel(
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
        this.id = id;
        this.manufacturerId = manufacturerId;
        this.manufacturerName = manufacturerName;
        this.modelName = modelName;
        this.aircraftType = aircraftType;
        this.passengerCapacity = passengerCapacity;
        this.cargoCapacityTons = cargoCapacityTons;
        this.flightRangeKm = flightRangeKm;
        this.fuelConsumptionLph = fuelConsumptionLph;
        this.cruiseSpeedKmh = cruiseSpeedKmh;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getManufacturerId() {
        return manufacturerId;
    }

    public void setManufacturerId(Long manufacturerId) {
        this.manufacturerId = manufacturerId;
    }

    public String getManufacturerName() {
        return manufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.manufacturerName = manufacturerName;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public AircraftType getAircraftType() {
        return aircraftType;
    }

    public void setAircraftType(AircraftType aircraftType) {
        this.aircraftType = aircraftType;
    }

    public int getPassengerCapacity() {
        return passengerCapacity;
    }

    public void setPassengerCapacity(int passengerCapacity) {
        this.passengerCapacity = passengerCapacity;
    }

    public double getCargoCapacityTons() {
        return cargoCapacityTons;
    }

    public void setCargoCapacityTons(double cargoCapacityTons) {
        this.cargoCapacityTons = cargoCapacityTons;
    }

    public int getFlightRangeKm() {
        return flightRangeKm;
    }

    public void setFlightRangeKm(int flightRangeKm) {
        this.flightRangeKm = flightRangeKm;
    }

    public double getFuelConsumptionLph() {
        return fuelConsumptionLph;
    }

    public void setFuelConsumptionLph(double fuelConsumptionLph) {
        this.fuelConsumptionLph = fuelConsumptionLph;
    }

    public int getCruiseSpeedKmh() {
        return cruiseSpeedKmh;
    }

    public void setCruiseSpeedKmh(int cruiseSpeedKmh) {
        this.cruiseSpeedKmh = cruiseSpeedKmh;
    }
}
