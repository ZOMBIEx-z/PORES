package com.pores.airline.view;

import com.pores.airline.domain.Manufacturer;

public record ManufacturerView(
        Long id,
        String name,
        String country,
        int foundedYear
) {
    public static ManufacturerView fromDomain(Manufacturer manufacturer) {
        return new ManufacturerView(
                manufacturer.getId(),
                manufacturer.getName(),
                manufacturer.getCountry(),
                manufacturer.getFoundedYear()
        );
    }
}
