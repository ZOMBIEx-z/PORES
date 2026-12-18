package com.pores.airline.domain;

public class PassengerAircraft extends Aircraft {
    private Integer businessSeats;

    public PassengerAircraft() {
    }

    public Integer getBusinessSeats() {
        return businessSeats;
    }

    public void setBusinessSeats(Integer businessSeats) {
        this.businessSeats = businessSeats;
    }

    @Override
    public AircraftType getAircraftType() {
        return AircraftType.PASSENGER;
    }

    @Override
    public String getSpecificationSummary() {
        int biz = businessSeats != null ? businessSeats : 0;
        return String.format("Passenger (%d seats, %d business), range %d km",
                getPassengerCapacity(), biz, getFlightRangeKm());
    }
}
