package com.pores.airline.controller;

import com.pores.airline.service.AircraftModelService;
import com.pores.airline.service.AircraftService;
import com.pores.airline.service.AirlineService;
import com.pores.airline.service.ManufacturerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HelloController {

    private final AirlineService airlineService;
    private final ManufacturerService manufacturerService;
    private final AircraftModelService aircraftModelService;
    private final AircraftService aircraftService;

    public HelloController(
            AirlineService airlineService,
            ManufacturerService manufacturerService,
            AircraftModelService aircraftModelService,
            AircraftService aircraftService
    ) {
        this.airlineService = airlineService;
        this.manufacturerService = manufacturerService;
        this.aircraftModelService = aircraftModelService;
        this.aircraftService = aircraftService;
    }

    @GetMapping({"/", "/hello"})
    public String showHomePage(Model model) {
        model.addAttribute("greeting", "Hello, world!");
        model.addAttribute("airlinesCount", airlineService.count());
        model.addAttribute("manufacturersCount", manufacturerService.count());
        model.addAttribute("modelsCount", aircraftModelService.count());
        model.addAttribute("aircraftsCount", aircraftService.count());
        return "hello";
    }
}
