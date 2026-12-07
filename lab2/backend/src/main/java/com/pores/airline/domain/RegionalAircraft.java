package com.pores.airline.domain;

public class RegionalAircraft extends Aircraft {
    private Boolean shortRunwayCapable;

    public RegionalAircraft() {
    }

    public Boolean getShortRunwayCapable() {
        return shortRunwayCapable;
    }

    public void setShortRunwayCapable(Boolean shortRunwayCapable) {
        this.shortRunwayCapable = shortRunwayCapable;
    }

    @Override
    public AircraftType getAircraftType() {
        return AircraftType.REGIONAL;
    }

    @Override
    public String getSpecificationSummary() {
        boolean stol = Boolean.TRUE.equals(shortRunwayCapable);
        return String.format("Regional (%d seats, STOL=%s), range %d km",
                getPassengerCapacity(), stol ? "yes" : "no", getFlightRangeKm());
    }
}
