
package com.aashi.eventbooking.controller;

import com.aashi.eventbooking.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private static final String EVENT_JSON = """
        {
            "eventCode": "TECH2027",
            "name": "Java Developer Conference",
            "venue": "Delhi",
            "category": "Technology",
            "dateTime": "2027-06-15T10:00:00",
            "ticketPrice": 499.00,
            "availableSeats": 100
        }
        """;

    @Test
    void shouldRejectEventCreationWithoutToken() throws Exception {
        mockMvc.perform(post("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(EVENT_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectEventCreationForNormalUser() throws Exception {
        String token = jwtService.generateToken(
                "user@example.com", "USER"
        );

        mockMvc.perform(post("/api/events")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(EVENT_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowEventCreationForAdmin() throws Exception {
        String token = jwtService.generateToken(
                "admin@example.com", "ADMIN"
        );

        mockMvc.perform(post("/api/events")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(EVENT_JSON))
                .andExpect(status().isCreated());
    }
}
