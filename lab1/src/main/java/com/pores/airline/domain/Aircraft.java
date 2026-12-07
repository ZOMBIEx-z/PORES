package com.pores.airline.domain;

/**
 * Abstract base class in the Aircraft domain hierarchy.
 */
public abstract class Aircraft {
    private Long id;
    private Long airlineId;
    private String airlineName;
    private Long modelId;
    private String modelName;
    private String manufacturerName;
    private String registrationNumber;
    private int manufactureYear;
    private AircraftStatus status;
    private int flightHours;
    private int passengerCapacity;
    private double cargoCapacityTons;
    private int flightRangeKm;
    private double fuelConsumptionLph;
    private int cruiseSpeedKmh;

    protected Aircraft() {
    }

    public abstract AircraftType getAircraftType();

    public abstract String getSpecificationSummary();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAirlineId() {
        return airlineId;
    }

    public void setAirlineId(Long airlineId) {
        this.airlineId = airlineId;
    }

    public String getAirlineName() {
        return airlineName;
    }

    public void setAirlineName(String airlineName) {
        this.airlineName = airlineName;
    }

    public Long getModelId() {
        return modelId;
    }

    public void setModelId(Long modelId) {
        this.modelId = modelId;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getManufacturerName() {
        return manufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.manufacturerName = manufacturerName;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public int getManufactureYear() {
        return manufactureYear;
    }

    public void setManufactureYear(int manufactureYear) {
        this.manufactureYear = manufactureYear;
    }

    public AircraftStatus getStatus() {
        return status;
    }

    public void setStatus(AircraftStatus status) {
        this.status = status;
    }

    public int getFlightHours() {
        return flightHours;
    }

    public void setFlightHours(int flightHours) {
        this.flightHours = flightHours;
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
