
package com.aashi.eventbooking.controller;

import com.aashi.eventbooking.security.JwtService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@SpringBootTest
@AutoConfigureMockMvc
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private String createEventJson() {
        return """
            {
                "eventCode": "%s",
                "name": "Java Developer Conference",
                "venue": "Delhi",
                "category": "Technology",
                "dateTime": "2027-06-15T10:00:00",
                "ticketPrice": 499.00,
                "availableSeats": 100
            }
            """.formatted("TECH-" + UUID.randomUUID());
    }

    @Test
    void shouldRejectEventCreationWithoutToken() throws Exception {
        mockMvc.perform(post("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(createEventJson()))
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
                .content(createEventJson()))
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
                .content(createEventJson()))
                .andExpect(status().isCreated());
    }


@Test
void shouldRejectEventWithMissingName() throws Exception {
    String json = createEventJson()
            .replace("\"name\": \"Java Developer Conference\",", "\"name\": \"\",");

    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    mockMvc.perform(post("/api/events")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest());
}

@Test
void shouldRejectEventWithPastDate() throws Exception {
    String json = createEventJson()
            .replace("2027-06-15T10:00:00", "2020-01-01T10:00:00");

    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    mockMvc.perform(post("/api/events")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest());
}

@Test
void shouldRejectEventWithNegativeTicketPrice() throws Exception {
    String json = createEventJson()
            .replace("499.00", "-100.00");

    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    mockMvc.perform(post("/api/events")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest());
}

@Test
void shouldRejectEventWithNegativeSeats() throws Exception {
    String json = createEventJson()
            .replace("\"availableSeats\": 100", "\"availableSeats\": -5");

    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    mockMvc.perform(post("/api/events")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json))
            .andExpect(status().isBadRequest());
}

@Test
void shouldRejectDuplicateEventCode() throws Exception {
    String eventJson = createEventJson();
    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    mockMvc.perform(post("/api/events")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(eventJson))
            .andExpect(status().isCreated());

    mockMvc.perform(post("/api/events")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(eventJson))
            .andExpect(status().isConflict());
}

}
