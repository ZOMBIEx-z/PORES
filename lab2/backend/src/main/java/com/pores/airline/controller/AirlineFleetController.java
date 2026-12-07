package com.pores.airline.controller;

import com.pores.airline.domain.AircraftType;
import com.pores.airline.service.AirlineFleetService;
import com.pores.airline.view.AircraftStatusUpdateRequest;
import com.pores.airline.view.AircraftTransferRequest;
import com.pores.airline.view.AircraftView;
import com.pores.airline.view.FleetSummaryView;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AirlineFleetController {

    private final AirlineFleetService fleetService;

    public AirlineFleetController(AirlineFleetService fleetService) {
        this.fleetService = fleetService;
    }

    @GetMapping("/airlines/{airlineId}/fleet/summary")
    public FleetSummaryView getFleetSummary(
            @PathVariable Long airlineId,
            @RequestParam(defaultValue = "false") boolean activeOnly
    ) {
        return fleetService.getFleetSummary(airlineId, activeOnly);
    }

    @GetMapping("/airlines/{airlineId}/fleet/sorted-by-range")
    public List<AircraftView> getFleetSortedByRange(
            @PathVariable Long airlineId,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(defaultValue = "false") boolean activeOnly
    ) {
        return fleetService.getFleetSortedByRange(airlineId, direction, activeOnly)
                .stream()
                .map(AircraftView::fromDomain)
                .toList();
    }

    @GetMapping("/airlines/{airlineId}/fleet/search-fuel")
    public List<AircraftView> searchByFuelConsumption(
            @PathVariable Long airlineId,
            @RequestParam double minFuel,
            @RequestParam double maxFuel,
            @RequestParam(required = false) AircraftType type
    ) {
        return fleetService.findByFuelConsumptionRange(airlineId, minFuel, maxFuel, type)
                .stream()
                .map(AircraftView::fromDomain)
                .toList();
    }

    @PatchMapping("/aircrafts/{id}/status")
    public AircraftView updateAircraftStatus(
            @PathVariable Long id,
            @Valid @RequestBody AircraftStatusUpdateRequest request
    ) {
        return AircraftView.fromDomain(fleetService.changeStatus(id, request.status()));
    }

    @PostMapping("/aircrafts/{id}/transfer")
    public AircraftView transferAircraft(
            @PathVariable Long id,
            @Valid @RequestBody AircraftTransferRequest request
    ) {
        return AircraftView.fromDomain(fleetService.transferToAirline(id, request.targetAirlineId()));
    }
}
