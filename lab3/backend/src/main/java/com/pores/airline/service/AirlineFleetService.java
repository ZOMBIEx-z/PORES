package com.pores.airline.service;

import com.pores.airline.dao.AircraftDao;
import com.pores.airline.dao.AirlineDao;
import com.pores.airline.domain.Aircraft;
import com.pores.airline.domain.AircraftStatus;
import com.pores.airline.domain.AircraftType;
import com.pores.airline.domain.Airline;
import com.pores.airline.view.AircraftTypeBreakdownView;
import com.pores.airline.view.AircraftView;
import com.pores.airline.view.AirlineView;
import com.pores.airline.view.FleetSummaryView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * Business logic service for Variant 9 (Airline):
 * - Total passenger capacity and cargo capacity calculation
 * - Sorting airline fleet by flight range
 * - Searching aircraft in the airline by fuel consumption range
 * - Aircraft lifecycle status transitions and inter-airline transfers
 */
@Service
public class AirlineFleetService {

    private final AirlineDao airlineDao;
    private final AircraftDao aircraftDao;

    public AirlineFleetService(AirlineDao airlineDao, AircraftDao aircraftDao) {
        this.airlineDao = airlineDao;
        this.aircraftDao = aircraftDao;
    }

    public FleetSummaryView getFleetSummary(Long airlineId, boolean activeOnly) {
        Airline airline = requireAirline(airlineId);
        List<Aircraft> allInAirline = aircraftDao.findByAirlineId(airlineId, false);
        List<Aircraft> selectedFleet = activeOnly
                ? allInAirline.stream().filter(a -> a.getStatus() == AircraftStatus.ACTIVE).toList()
                : allInAirline;

        int activeCount = (int) allInAirline.stream()
                .filter(a -> a.getStatus() == AircraftStatus.ACTIVE)
                .count();
        int totalPassengerCapacity = selectedFleet.stream()
                .mapToInt(Aircraft::getPassengerCapacity)
                .sum();
        double totalCargoCapacity = round2(selectedFleet.stream()
                .mapToDouble(Aircraft::getCargoCapacityTons)
                .sum());
        double avgRange = round2(selectedFleet.stream()
                .mapToInt(Aircraft::getFlightRangeKm)
                .average()
                .orElse(0.0));
        double avgFuel = round2(selectedFleet.stream()
                .mapToDouble(Aircraft::getFuelConsumptionLph)
                .average()
                .orElse(0.0));

        List<AircraftTypeBreakdownView> breakdown = Arrays.stream(AircraftType.values())
                .map(type -> {
                    List<Aircraft> ofType = selectedFleet.stream()
                            .filter(a -> a.getAircraftType() == type)
                            .toList();
                    int pax = ofType.stream().mapToInt(Aircraft::getPassengerCapacity).sum();
                    double cargo = round2(ofType.stream().mapToDouble(Aircraft::getCargoCapacityTons).sum());
                    return new AircraftTypeBreakdownView(type, ofType.size(), pax, cargo);
                })
                .toList();

        return new FleetSummaryView(
                AirlineView.fromDomain(airline),
                activeOnly,
                selectedFleet.size(),
                activeCount,
                totalPassengerCapacity,
                totalCargoCapacity,
                avgRange,
                avgFuel,
                breakdown,
                selectedFleet.stream().map(AircraftView::fromDomain).toList()
        );
    }

    public List<Aircraft> getFleetSortedByRange(Long airlineId, String direction, boolean activeOnly) {
        requireAirline(airlineId);
        boolean ascending = !"desc".equalsIgnoreCase(direction);
        return aircraftDao.findByAirlineIdSortedByRange(airlineId, ascending, activeOnly);
    }

    public List<Aircraft> findByFuelConsumptionRange(
            Long airlineId,
            double minFuel,
            double maxFuel,
            AircraftType type
    ) {
        requireAirline(airlineId);
        if (minFuel < 0 || maxFuel < 0) {
            throw new BusinessValidationException("Fuel consumption bounds must be non-negative");
        }
        if (minFuel > maxFuel) {
            throw new BusinessValidationException("minFuel cannot be greater than maxFuel");
        }
        return aircraftDao.findByAirlineIdAndFuelRange(airlineId, minFuel, maxFuel, type);
    }

    @Transactional
    public Aircraft changeStatus(Long aircraftId, AircraftStatus newStatus) {
        Aircraft aircraft = aircraftDao.findById(aircraftId)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft not found: id=" + aircraftId));
        if (aircraft.getStatus() == AircraftStatus.RETIRED && newStatus == AircraftStatus.ACTIVE) {
            throw new BusinessValidationException(
                    "Retired aircraft cannot return to ACTIVE directly; move it to MAINTENANCE first"
            );
        }
        aircraftDao.updateStatus(aircraftId, newStatus);
        return aircraftDao.findById(aircraftId).orElseThrow();
    }

    @Transactional
    public Aircraft transferToAirline(Long aircraftId, Long targetAirlineId) {
        Aircraft aircraft = aircraftDao.findById(aircraftId)
                .orElseThrow(() -> new ResourceNotFoundException("Aircraft not found: id=" + aircraftId));
        requireAirline(targetAirlineId);
        if (aircraft.getStatus() == AircraftStatus.RETIRED) {
            throw new BusinessValidationException("Retired aircraft cannot be transferred to another airline");
        }
        if (aircraft.getAirlineId().equals(targetAirlineId)) {
            throw new BusinessValidationException("Aircraft already belongs to the target airline");
        }
        aircraftDao.transferToAirline(aircraftId, targetAirlineId);
        return aircraftDao.findById(aircraftId).orElseThrow();
    }

    private Airline requireAirline(Long airlineId) {
        return airlineDao.findById(airlineId)
                .orElseThrow(() -> new ResourceNotFoundException("Airline not found: id=" + airlineId));
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
