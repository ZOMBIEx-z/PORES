package com.pores.airline;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AirlineApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void helloPageRendersGreetingAndCounts() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hello, world!")))
                .andExpect(content().string(containsString("/api/airlines")));
    }

    @Test
    void crudOperationsWorkAcrossAllFourTables() throws Exception {
        // 1. Manufacturer CRUD
        MvcResult mfgRes = mockMvc.perform(post("/api/manufacturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bombardier",
                                  "country": "Canada",
                                  "foundedYear": 1942
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Bombardier"))
                .andReturn();
        long manufacturerId = extractId(mfgRes);

        mockMvc.perform(put("/api/manufacturers/{id}", manufacturerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Bombardier Aviation",
                                  "country": "Canada",
                                  "foundedYear": 1942
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bombardier Aviation"));

        // 2. Airline CRUD
        MvcResult airlineRes = mockMvc.perform(post("/api/airlines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "LOT Polish Airlines",
                                  "iataCode": "lo",
                                  "country": "Poland",
                                  "foundedYear": 1928,
                                  "hubAirport": "waw"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.iataCode").value("LO"))
                .andReturn();
        long airlineId = extractId(airlineRes);

        // 3. Aircraft Model CRUD
        MvcResult modelRes = mockMvc.perform(post("/api/models")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "manufacturerId": %d,
                                  "modelName": "CRJ-900",
                                  "aircraftType": "REGIONAL",
                                  "passengerCapacity": 90,
                                  "cargoCapacityTons": 10.2,
                                  "flightRangeKm": 2956,
                                  "fuelConsumptionLph": 1450.0,
                                  "cruiseSpeedKmh": 829
                                }
                                """.formatted(manufacturerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.aircraftType").value("REGIONAL"))
                .andReturn();
        long modelId = extractId(modelRes);

        // 4. Aircraft CRUD (polymorphic RegionalAircraft)
        MvcResult aircraftRes = mockMvc.perform(post("/api/aircrafts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "airlineId": %d,
                                  "modelId": %d,
                                  "registrationNumber": "sp-eqa",
                                  "manufactureYear": 2022,
                                  "status": "ACTIVE",
                                  "flightHours": 1200,
                                  "shortRunwayCapable": true
                                }
                                """.formatted(airlineId, modelId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registrationNumber").value("SP-EQA"))
                .andExpect(jsonPath("$.aircraftType").value("REGIONAL"))
                .andExpect(jsonPath("$.shortRunwayCapable").value(true))
                .andReturn();
        long aircraftId = extractId(aircraftRes);

        mockMvc.perform(get("/api/aircrafts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(7))));

        // Cleanup in reverse FK order
        mockMvc.perform(delete("/api/aircrafts/{id}", aircraftId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/models/{id}", modelId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/airlines/{id}", airlineId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/manufacturers/{id}", manufacturerId)).andExpect(status().isNoContent());
    }

    private long extractId(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.get("id").asLong();
    }
}
