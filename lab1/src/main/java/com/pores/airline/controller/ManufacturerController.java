package com.pores.airline.controller;

import com.pores.airline.domain.Manufacturer;
import com.pores.airline.service.ManufacturerService;
import com.pores.airline.view.ManufacturerRequest;
import com.pores.airline.view.ManufacturerView;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/manufacturers")
public class ManufacturerController {

    private final ManufacturerService manufacturerService;

    public ManufacturerController(ManufacturerService manufacturerService) {
        this.manufacturerService = manufacturerService;
    }

    @GetMapping
    public List<ManufacturerView> listManufacturers() {
        return manufacturerService.findAll().stream().map(ManufacturerView::fromDomain).toList();
    }

    @GetMapping("/{id}")
    public ManufacturerView getManufacturer(@PathVariable Long id) {
        return ManufacturerView.fromDomain(manufacturerService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ManufacturerView createManufacturer(@Valid @RequestBody ManufacturerRequest req) {
        Manufacturer created = manufacturerService.create(
                new Manufacturer(null, req.name(), req.country(), req.foundedYear())
        );
        return ManufacturerView.fromDomain(created);
    }

    @PutMapping("/{id}")
    public ManufacturerView updateManufacturer(@PathVariable Long id, @Valid @RequestBody ManufacturerRequest req) {
        Manufacturer updated = manufacturerService.update(
                id,
                new Manufacturer(id, req.name(), req.country(), req.foundedYear())
        );
        return ManufacturerView.fromDomain(updated);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteManufacturer(@PathVariable Long id) {
        manufacturerService.delete(id);
    }
}
