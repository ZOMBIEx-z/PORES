package com.pores.airline.controller;

import com.pores.airline.domain.AircraftModel;
import com.pores.airline.service.AircraftModelService;
import com.pores.airline.view.AircraftModelRequest;
import com.pores.airline.view.AircraftModelView;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/models")
public class AircraftModelController {

    private final AircraftModelService aircraftModelService;

    public AircraftModelController(AircraftModelService aircraftModelService) {
        this.aircraftModelService = aircraftModelService;
    }

    @GetMapping
    public List<AircraftModelView> listModels() {
        return aircraftModelService.findAll().stream().map(AircraftModelView::fromDomain).toList();
    }

    @GetMapping("/{id}")
    public AircraftModelView getModel(@PathVariable Long id) {
        return AircraftModelView.fromDomain(aircraftModelService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AircraftModelView createModel(@Valid @RequestBody AircraftModelRequest req) {
        AircraftModel created = aircraftModelService.create(toEntity(req));
        return AircraftModelView.fromDomain(created);
    }

    @PutMapping("/{id}")
    public AircraftModelView updateModel(@PathVariable Long id, @Valid @RequestBody AircraftModelRequest req) {
        AircraftModel updated = aircraftModelService.update(id, toEntity(req));
        return AircraftModelView.fromDomain(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModel(@PathVariable Long id) {
        aircraftModelService.delete(id);
    }

    private AircraftModel toEntity(AircraftModelRequest req) {
        return new AircraftModel(
                null,
                req.manufacturerId(),
                null,
                req.modelName(),
                req.aircraftType(),
                req.passengerCapacity(),
                req.cargoCapacityTons(),
                req.flightRangeKm(),
                req.fuelConsumptionLph(),
                req.cruiseSpeedKmh()
        );
    }
}
