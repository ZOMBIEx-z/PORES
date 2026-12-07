package com.pores.airline.domain;

public class CargoAircraft extends Aircraft {
    private Integer maxPalletCount;

    public CargoAircraft() {
    }

    public Integer getMaxPalletCount() {
        return maxPalletCount;
    }

    public void setMaxPalletCount(Integer maxPalletCount) {
        this.maxPalletCount = maxPalletCount;
    }

    @Override
    public AircraftType getAircraftType() {
        return AircraftType.CARGO;
    }

    @Override
    public String getSpecificationSummary() {
        int pallets = maxPalletCount != null ? maxPalletCount : 0;
        return String.format("Cargo (%.1f t payload, %d pallets), range %d km",
                getCargoCapacityTons(), pallets, getFlightRangeKm());
    }
}
