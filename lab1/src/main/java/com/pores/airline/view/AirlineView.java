package com.pores.airline.view;

import com.pores.airline.domain.Airline;

public record AirlineView(
        Long id,
        String name,
        String iataCode,
        String country,
        int foundedYear,
        String hubAirport
) {
    public static AirlineView fromDomain(Airline airline) {
        return new AirlineView(
                airline.getId(),
                airline.getName(),
                airline.getIataCode(),
                airline.getCountry(),
                airline.getFoundedYear(),
                airline.getHubAirport()
        );
    }
}
