package com.pores.airline.view;

import com.pores.airline.domain.AircraftType;
import com.pores.airline.domain.CharterRequest;
import com.pores.airline.domain.CharterStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CharterRequestView(
        Long id,
        Long userId,
        String username,
        String userFullName,
        Long aircraftId,
        String registrationNumber,
        String modelName,
        String airlineName,
        AircraftType aircraftType,
        LocalDate departureDate,
        int passengerCount,
        double cargoTons,
        String routeFrom,
        String routeTo,
        String notes,
        CharterStatus status,
        LocalDateTime createdAt
) {
    public static CharterRequestView from(CharterRequest r) {
        return new CharterRequestView(
                r.getId(),
                r.getUserId(),
                r.getUsername(),
                r.getUserFullName(),
                r.getAircraftId(),
                r.getRegistrationNumber(),
                r.getModelName(),
                r.getAirlineName(),
                r.getAircraftType(),
                r.getDepartureDate(),
                r.getPassengerCount(),
                r.getCargoTons(),
                r.getRouteFrom(),
                r.getRouteTo(),
                r.getNotes(),
                r.getStatus(),
                r.getCreatedAt()
        );
    }
}
