package com.pores.airline;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pores.airline.dao.UserDao;
import com.pores.airline.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminAndCharterIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void adminCanPerformAirlineCrudLifecycle() throws Exception {
        UserPrincipal admin = new UserPrincipal(userDao.findByUsername("admin").orElseThrow());

        MvcResult created = mockMvc.perform(post("/api/airlines")
                        .with(user(admin))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Lab4 Air",
                                  "iataCode": "L4",
                                  "country": "Belarus",
                                  "foundedYear": 2024,
                                  "hubAirport": "MSQ"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Lab4 Air"))
                .andReturn();

        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/airlines/" + id)
                        .with(user(admin))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Lab4 Air Updated",
                                  "iataCode": "L4",
                                  "country": "Belarus",
                                  "foundedYear": 2025,
                                  "hubAirport": "MSQ"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lab4 Air Updated"));

        mockMvc.perform(delete("/api/airlines/" + id)
                        .with(user(admin))
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    void userCreatesCharterAdminApprovesAndUserCannotModerate() throws Exception {
        UserPrincipal regular = new UserPrincipal(userDao.findByUsername("user").orElseThrow());
        UserPrincipal admin = new UserPrincipal(userDao.findByUsername("admin").orElseThrow());

        String date = LocalDate.now().plusDays(12).toString();
        MvcResult created = mockMvc.perform(post("/api/charters")
                        .with(user(regular))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aircraftId": 1,
                                  "departureDate": "%s",
                                  "passengerCount": 42,
                                  "cargoTons": 1.5,
                                  "routeFrom": "MSQ",
                                  "routeTo": "VIE",
                                  "notes": "MockMvc end-to-end flow"
                                }
                                """.formatted(date)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        long charterId = node.get("id").asLong();

        // USER cannot approve or delete charters
        mockMvc.perform(patch("/api/charters/" + charterId + "/status")
                        .with(user(regular))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/charters/" + charterId)
                        .with(user(regular))
                        .with(csrf()))
                .andExpect(status().isForbidden());

        // ADMIN approves and can list all users & charters
        mockMvc.perform(patch("/api/charters/" + charterId + "/status")
                        .with(user(admin))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));

        mockMvc.perform(get("/api/admin/users").with(user(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").exists());

        // Cleanup
        mockMvc.perform(delete("/api/charters/" + charterId)
                        .with(user(admin))
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
