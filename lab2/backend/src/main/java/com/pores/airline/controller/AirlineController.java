package com.pores.airline.controller;

import com.pores.airline.domain.Airline;
import com.pores.airline.service.AirlineService;
import com.pores.airline.view.AirlineRequest;
import com.pores.airline.view.AirlineView;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/airlines")
public class AirlineController {

    private final AirlineService airlineService;

    public AirlineController(AirlineService airlineService) {
        this.airlineService = airlineService;
    }

    @GetMapping
    public List<AirlineView> listAirlines() {
        return airlineService.findAll().stream().map(AirlineView::fromDomain).toList();
    }

    @GetMapping("/{id}")
    public AirlineView getAirline(@PathVariable Long id) {
        return AirlineView.fromDomain(airlineService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AirlineView createAirline(@Valid @RequestBody AirlineRequest req) {
        Airline created = airlineService.create(toEntity(req));
        return AirlineView.fromDomain(created);
    }

    @PutMapping("/{id}")
    public AirlineView updateAirline(@PathVariable Long id, @Valid @RequestBody AirlineRequest req) {
        Airline updated = airlineService.update(id, toEntity(req));
        return AirlineView.fromDomain(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAirline(@PathVariable Long id) {
        airlineService.delete(id);
    }

    private Airline toEntity(AirlineRequest req) {
        return new Airline(null, req.name(), req.iataCode(), req.country(), req.foundedYear(), req.hubAirport());
    }
}
