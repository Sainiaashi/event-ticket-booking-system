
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

import com.aashi.eventbooking.entity.Event;
import com.aashi.eventbooking.repository.EventRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

@SpringBootTest
@AutoConfigureMockMvc
class EventControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
private EventRepository eventRepository;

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


@Test
void shouldReturnUpcomingEventsForAuthenticatedUser() throws Exception {
    Event event = createTestEvent(
            "UPCOMING-" + UUID.randomUUID(),
            "Upcoming Java Meetup",
            LocalDateTime.now().plusDays(10)
    );
    eventRepository.save(event);

    String token = jwtService.generateToken("user@example.com", "USER");

    mockMvc.perform(get("/api/events")
            .header("Authorization", "Bearer " + token)
            .param("page", "0")
            .param("size", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[*].name")
                    .value(org.hamcrest.Matchers.hasItem("Upcoming Java Meetup")));
}

@Test
void shouldRejectUpcomingEventsRequestWithoutToken() throws Exception {
    mockMvc.perform(get("/api/events"))
            .andExpect(status().isUnauthorized());
}

@Test
void shouldExcludePastEvents() throws Exception {
    Event pastEvent = createTestEvent(
            "PAST-" + UUID.randomUUID(),
            "Past Java Meetup",
            LocalDateTime.now().minusDays(5)
    );
    eventRepository.save(pastEvent);

    String token = jwtService.generateToken("user@example.com", "USER");

    String response = mockMvc.perform(get("/api/events")
            .header("Authorization", "Bearer " + token)
            .param("page", "0")
            .param("size", "100"))
            .andExpect(status().isOk())
            .andReturn()
            .getResponse()
            .getContentAsString();

    org.junit.jupiter.api.Assertions.assertFalse(
            response.contains("Past Java Meetup")
    );
}

@Test
void shouldRespectPaginationSize() throws Exception {
    Event event = createTestEvent(
            "PAGE-" + UUID.randomUUID(),
            "Pagination Test Event",
            LocalDateTime.now().plusDays(15)
    );
    eventRepository.save(event);

    String token = jwtService.generateToken("user@example.com", "USER");

    mockMvc.perform(get("/api/events")
            .header("Authorization", "Bearer " + token)
            .param("page", "0")
            .param("size", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size").value(1))
            .andExpect(jsonPath("$.number").value(0));
}

private Event createTestEvent(
        String eventCode,
        String name,
        LocalDateTime dateTime) {

    return new Event(
            eventCode,
            name,
            "Delhi",
            "Technology",
            dateTime,
            new BigDecimal("499.00"),
            100
    );
}


@Test
void shouldSearchEventsByPartialName() throws Exception {
    String unique = UUID.randomUUID().toString();

    Event event = createTestEvent(
        "SEARCH-" + unique,
        "UniqueWorkshop-" + unique,
        LocalDateTime.now().plusDays(30)
    );

    eventRepository.save(event);

    String token = jwtService.generateToken("user@example.com", "USER");

    mockMvc.perform(get("/api/events/search")
            .header("Authorization", "Bearer " + token)
            .param("name", "UniqueWorkshop-" + unique)
            .param("page", "0")
            .param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].name")
            .value(org.hamcrest.Matchers.hasItem("UniqueWorkshop-" + unique)));
}


@Test
void shouldSearchEventsUsingCombinedFilters() throws Exception {
    String unique = UUID.randomUUID().toString();

    Event matchingEvent = new Event(
        "FILTER-" + unique,
        "Unique Backend Conference " + unique,
        "UniqueVenue-" + unique,
        "UniqueCategory-" + unique,
        LocalDateTime.now().plusDays(30),
        new BigDecimal("799.00"),
        100
    );

    eventRepository.save(matchingEvent);

    String token = jwtService.generateToken("user@example.com", "USER");

    mockMvc.perform(get("/api/events/search")
            .header("Authorization", "Bearer " + token)
            .param("name", "Unique Backend Conference")
            .param("venue", "UniqueVenue-" + unique)
            .param("category", "UniqueCategory-" + unique)
            .param("minPrice", "799")
            .param("maxPrice", "799")
            .param("dateFrom", LocalDateTime.now().plusDays(1).toString())
            .param("dateTo", LocalDateTime.now().plusDays(60).toString())
            .param("page", "0")
            .param("size", "10"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[*].eventCode")
            .value(org.hamcrest.Matchers.hasItem("FILTER-" + unique)));
}

@Test
void shouldRejectEventSearchWithoutToken() throws Exception {
    mockMvc.perform(get("/api/events/search")
            .param("name", "Java"))
            .andExpect(status().isUnauthorized());
}

@Test
void shouldAllowAdminToUpdateEvent() throws Exception {
    Event event = eventRepository.save(createTestEvent(
        "UPDATE-" + UUID.randomUUID(),
        "Original Java Workshop",
        LocalDateTime.now().plusDays(30)
    ));

    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    String updatedJson = createEventJson()
        .replace("Java Developer Conference", "Updated Java Workshop");

    mockMvc.perform(put("/api/events/" + event.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(updatedJson))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated Java Workshop"));
}

@Test
void shouldRejectEventUpdateWithoutToken() throws Exception {
    mockMvc.perform(put("/api/events/1")
            .contentType(MediaType.APPLICATION_JSON)
            .content(createEventJson()))
        .andExpect(status().isUnauthorized());
}

@Test
void shouldRejectEventUpdateForNormalUser() throws Exception {
    String token = jwtService.generateToken("user@example.com", "USER");

    mockMvc.perform(put("/api/events/1")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(createEventJson()))
        .andExpect(status().isForbidden());
}

@Test
void shouldReturnNotFoundWhenUpdatingNonExistingEvent() throws Exception {
    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    mockMvc.perform(put("/api/events/999999")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(createEventJson()))
        .andExpect(status().isNotFound());
}

@Test
void shouldRejectEventUpdateWithInvalidData() throws Exception {
    Event event = eventRepository.save(createTestEvent(
        "INVALID-UPDATE-" + UUID.randomUUID(),
        "Original Workshop",
        LocalDateTime.now().plusDays(30)
    ));

    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    String invalidJson = createEventJson()
        .replace("\"name\": \"Java Developer Conference\",", "\"name\": \"\",");

    mockMvc.perform(put("/api/events/" + event.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(invalidJson))
        .andExpect(status().isBadRequest());
}


@Test
void shouldRejectUpdateWithDuplicateEventCode() throws Exception {
    String duplicateCode = "DUPLICATE-" + UUID.randomUUID();

    Event firstEvent = eventRepository.save(createTestEvent(
        duplicateCode,
        "First Java Workshop",
        LocalDateTime.now().plusDays(30)
    ));

    Event secondEvent = eventRepository.save(createTestEvent(
        "SECOND-" + UUID.randomUUID(),
        "Second Java Workshop",
        LocalDateTime.now().plusDays(40)
    ));

    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    String updateJson = """
        {
            "eventCode": "%s",
            "name": "Updated Workshop",
            "venue": "Delhi",
            "category": "Technology",
            "dateTime": "2027-08-15T10:00:00",
            "ticketPrice": 599.00,
            "availableSeats": 100
        }
        """.formatted(duplicateCode);

    mockMvc.perform(put("/api/events/" + secondEvent.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content(updateJson))
        .andExpect(status().isConflict());
}


@Test
void shouldAllowAdminToAddSeats() throws Exception {
    Event event = eventRepository.save(createTestEvent(
        "SEATS-" + UUID.randomUUID(),
        "Java Workshop",
        LocalDateTime.now().plusDays(30)
    ));

    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    mockMvc.perform(post("/api/events/" + event.getId() + "/add-seats")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "seats": 50
                }
                """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.availableSeats").value(150));
}

@Test
void shouldRejectAddingSeatsForNormalUser() throws Exception {
    String token = jwtService.generateToken("user@example.com", "USER");

    mockMvc.perform(post("/api/events/1/add-seats")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "seats": 50
                }
                """))
        .andExpect(status().isForbidden());
}

@Test
void shouldRejectAddingSeatsWithoutToken() throws Exception {
    mockMvc.perform(post("/api/events/1/add-seats")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "seats": 50
                }
                """))
        .andExpect(status().isUnauthorized());
}

@Test
void shouldRejectAddingZeroSeats() throws Exception {
    Event event = eventRepository.save(createTestEvent(
        "ZERO-SEATS-" + UUID.randomUUID(),
        "Java Workshop",
        LocalDateTime.now().plusDays(30)
    ));

    String token = jwtService.generateToken("admin@example.com", "ADMIN");

    mockMvc.perform(post("/api/events/" + event.getId() + "/add-seats")
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "seats": 0
                }
                """))
        .andExpect(status().isBadRequest());
}


}
