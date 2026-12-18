package com.pores.airline;

import com.pores.airline.dao.UserDao;
import com.pores.airline.domain.UserAccount;
import com.pores.airline.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Lab3SecurityAndValidationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserDao userDao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void anonymousCanReadCatalogButCannotAccessProtectedEndpoints() throws Exception {
        mockMvc.perform(get("/api/airlines")).andExpect(status().isOk());
        mockMvc.perform(get("/api/aircrafts")).andExpect(status().isOk());
        mockMvc.perform(get("/api/charters/my")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/airlines")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Test\",\"iataCode\":\"TT\",\"country\":\"BY\",\"foundedYear\":2020,\"hubAirport\":\"MSQ\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void regularUserGetsForbiddenOnAdminEndpoints() throws Exception {
        UserAccount regular = userDao.findByUsername("user").orElseThrow();
        UserPrincipal principal = new UserPrincipal(regular);

        mockMvc.perform(get("/api/charters/my").with(user(principal)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/charters").with(user(principal)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/users").with(user(principal)))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/airlines")
                        .with(user(principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Blocked\",\"iataCode\":\"BK\",\"country\":\"BY\",\"foundedYear\":2021,\"hubAirport\":\"MSQ\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrationValidatesFieldsAndStoresBcryptHash() throws Exception {
        // Duplicate username/email and password mismatch
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "user",
                                  "email": "user@pores.local",
                                  "fullName": "Duplicate",
                                  "password": "password123",
                                  "confirmPassword": "different"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.username").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.confirmPassword").exists());

        // Short password caught by Jakarta Bean Validation
        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "shortpw",
                                  "email": "shortpw@pores.local",
                                  "fullName": "Short Pass",
                                  "password": "123",
                                  "confirmPassword": "123"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").exists());

        // Valid registration + session persistence
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "alice_test",
                                  "email": "alice_test@pores.local",
                                  "fullName": "Alice Test",
                                  "password": "secretPassword1",
                                  "confirmPassword": "secretPassword1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("alice_test"))
                .andExpect(jsonPath("$.roles[0]").value("ROLE_USER"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        mockMvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice_test"));

        UserAccount stored = userDao.findByUsername("alice_test").orElseThrow();
        assertNotEquals("secretPassword1", stored.getPasswordHash());
        assertTrue(passwordEncoder.matches("secretPassword1", stored.getPasswordHash()));
    }

    @Test
    void charterValidationRejectsPastDateNegativeCountAndExcessCapacity() throws Exception {
        UserAccount regular = userDao.findByUsername("user").orElseThrow();
        UserPrincipal principal = new UserPrincipal(regular);

        String yesterday = LocalDate.now().minusDays(1).toString();
        mockMvc.perform(post("/api/charters")
                        .with(user(principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aircraftId": 1,
                                  "departureDate": "%s",
                                  "passengerCount": -5,
                                  "cargoTons": 1.0,
                                  "routeFrom": "MSQ",
                                  "routeTo": "MSQ"
                                }
                                """.formatted(yesterday)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.departureDate").exists())
                .andExpect(jsonPath("$.fieldErrors.passengerCount").exists());

        String nextWeek = LocalDate.now().plusDays(7).toString();
        mockMvc.perform(post("/api/charters")
                        .with(user(principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aircraftId": 1,
                                  "departureDate": "%s",
                                  "passengerCount": 999,
                                  "cargoTons": 500.0,
                                  "routeFrom": "MSQ",
                                  "routeTo": "MSQ"
                                }
                                """.formatted(nextWeek)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.passengerCount").exists())
                .andExpect(jsonPath("$.fieldErrors.cargoTons").exists())
                .andExpect(jsonPath("$.fieldErrors.routeTo").exists());

        mockMvc.perform(post("/api/charters")
                        .with(user(principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "aircraftId": 1,
                                  "departureDate": "%s",
                                  "passengerCount": 50,
                                  "cargoTons": 2.0,
                                  "routeFrom": "MSQ",
                                  "routeTo": "IST",
                                  "notes": "Integration test charter"
                                }
                                """.formatted(nextWeek)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.routeTo").value("IST"));
    }
}
