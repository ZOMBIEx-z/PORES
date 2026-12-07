package com.pores.airline.controller;

import com.pores.airline.domain.Aircraft;
import com.pores.airline.service.AircraftService;
import com.pores.airline.view.AircraftRequest;
import com.pores.airline.view.AircraftView;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/aircrafts")
public class AircraftController {

    private final AircraftService aircraftService;

    public AircraftController(AircraftService aircraftService) {
        this.aircraftService = aircraftService;
    }

    @GetMapping
    public List<AircraftView> listAircrafts() {
        return aircraftService.findAll().stream().map(AircraftView::fromDomain).toList();
    }

    @GetMapping("/{id}")
    public AircraftView getAircraft(@PathVariable Long id) {
        return AircraftView.fromDomain(aircraftService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AircraftView createAircraft(@Valid @RequestBody AircraftRequest req) {
        Aircraft created = aircraftService.create(
                req.airlineId(),
                req.modelId(),
                req.registrationNumber(),
                req.manufactureYear(),
                req.status(),
                req.flightHours(),
                req.businessSeats(),
                req.maxPalletCount(),
                req.shortRunwayCapable()
        );
        return AircraftView.fromDomain(created);
    }

    @PutMapping("/{id}")
    public AircraftView updateAircraft(@PathVariable Long id, @Valid @RequestBody AircraftRequest req) {
        Aircraft updated = aircraftService.update(
                id,
                req.airlineId(),
                req.modelId(),
                req.registrationNumber(),
                req.manufactureYear(),
                req.status(),
                req.flightHours(),
                req.businessSeats(),
                req.maxPalletCount(),
                req.shortRunwayCapable()
        );
        return AircraftView.fromDomain(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAircraft(@PathVariable Long id) {
        aircraftService.delete(id);
    }
}
