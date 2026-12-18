package com.pores.airline;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AirlineFleetBusinessTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void calculatesTotalCapacityAndCargoForBelavia() throws Exception {
        // Seed data for Belavia (id=1):
        // EW-455PA (Boeing 737-800, ACTIVE): pax=189, cargo=20.5
        // EW-555PO (Embraer E195-E2, ACTIVE): pax=125, cargo=13.5
        // EW-777CR (Boeing 777F, MAINTENANCE): pax=0, cargo=102.0
        mockMvc.perform(get("/api/airlines/1/fleet/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.airline.iataCode").value("B2"))
                .andExpect(jsonPath("$.totalAircraftCount").value(3))
                .andExpect(jsonPath("$.activeAircraftCount").value(2))
                .andExpect(jsonPath("$.totalPassengerCapacity").value(314))
                .andExpect(jsonPath("$.totalCargoCapacityTons", closeTo(136.0, 0.01)))
                .andExpect(jsonPath("$.breakdownByType", hasSize(3)));

        mockMvc.perform(get("/api/airlines/1/fleet/summary").param("activeOnly", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAircraftCount").value(2))
                .andExpect(jsonPath("$.totalPassengerCapacity").value(314))
                .andExpect(jsonPath("$.totalCargoCapacityTons", closeTo(34.0, 0.01)));
    }

    @Test
    void sortsFleetByFlightRangeAscAndDesc() throws Exception {
        mockMvc.perform(get("/api/airlines/1/fleet/sorted-by-range").param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].flightRangeKm").value(4815))
                .andExpect(jsonPath("$[1].flightRangeKm").value(5436))
                .andExpect(jsonPath("$[2].flightRangeKm").value(9200));

        mockMvc.perform(get("/api/airlines/1/fleet/sorted-by-range").param("direction", "desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].flightRangeKm").value(9200))
                .andExpect(jsonPath("$[2].flightRangeKm").value(4815));
    }

    @Test
    void searchesFleetByFuelConsumptionRange() throws Exception {
        mockMvc.perform(get("/api/airlines/1/fleet/search-fuel")
                        .param("minFuel", "1800")
                        .param("maxFuel", "3000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].registrationNumber").value("EW-555PO"))
                .andExpect(jsonPath("$[1].registrationNumber").value("EW-455PA"));

        mockMvc.perform(get("/api/airlines/1/fleet/search-fuel")
                        .param("minFuel", "5000")
                        .param("maxFuel", "1000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void enforcesStatusTransitionAndTransferBusinessRules() throws Exception {
        // Move aircraft 3 (MAINTENANCE) -> RETIRED -> ACTIVE should fail
        mockMvc.perform(patch("/api/aircrafts/3/status")
                        .with(user("admin").roles("ADMIN", "USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RETIRED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETIRED"));

        mockMvc.perform(patch("/api/aircrafts/3/status")
                        .with(user("admin").roles("ADMIN", "USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"ACTIVE\"}"))
                .andExpect(status().isBadRequest());

        // Transferring a retired aircraft is rejected
        mockMvc.perform(post("/api/aircrafts/3/transfer")
                        .with(user("admin").roles("ADMIN", "USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"targetAirlineId\":2}"))
                .andExpect(status().isBadRequest());

        // Restore status to MAINTENANCE for clean state
        mockMvc.perform(patch("/api/aircrafts/3/status")
                        .with(user("admin").roles("ADMIN", "USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"MAINTENANCE\"}"))
                .andExpect(status().isOk());
    }
}
