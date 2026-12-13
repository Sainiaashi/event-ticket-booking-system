
package com.aashi.eventbooking.controller;

import com.aashi.eventbooking.entity.Event;
import com.aashi.eventbooking.repository.EventRepository;
import com.aashi.eventbooking.security.JwtService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.aashi.eventbooking.entity.User;
import com.aashi.eventbooking.repository.UserRepository;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.springframework.test.web.servlet.MvcResult;
import com.jayway.jsonpath.JsonPath;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;


@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
private UserRepository userRepository;

    private Event createEvent(int seats) {
        String unique = UUID.randomUUID().toString();

        return eventRepository.save(new Event(
            "BOOK-" + unique,
            "Java Booking Event " + unique,
            "Delhi",
            "Technology",
            LocalDateTime.now().plusDays(30),
            new BigDecimal("500.00"),
            seats
        ));
    }

    private String createUserAndGetToken() {
    String email = "user-" + UUID.randomUUID() + "@example.com";

    User user = new User(
        "Test User",
        email,
        "test-password-hash"
    );

    userRepository.save(user);

    return jwtService.generateToken(email, "USER");
}

    @Test
    void shouldAllowAuthenticatedUserToBookTickets() throws Exception {
        Event event = createEvent(100);
        String token = createUserAndGetToken();

        mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "tickets": 5
                    }
                    """))
            .andExpect(status().isCreated());

        Event updatedEvent = eventRepository.findById(event.getId())
            .orElseThrow();

        assertEquals(95, updatedEvent.getAvailableSeats());
    }

    @Test
    void shouldRejectBookingWithoutAuthentication() throws Exception {
        Event event = createEvent(100);

        mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "tickets": 2
                    }
                    """))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectBookingWhenTicketsExceedAvailableSeats() throws Exception {
        Event event = createEvent(3);
        String token = createUserAndGetToken();

        mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "tickets": 5
                    }
                    """))
            .andExpect(status().isBadRequest());

        Event unchangedEvent = eventRepository.findById(event.getId())
            .orElseThrow();

        assertEquals(3, unchangedEvent.getAvailableSeats());
    }

    @Test
    void shouldRejectBookingWithZeroTickets() throws Exception {
        Event event = createEvent(100);
        String token = createUserAndGetToken();

        mockMvc.perform(post("/api/events/" + event.getId() + "/book")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "tickets": 0
                    }
                    """))
            .andExpect(status().isBadRequest());
    }

@Test
void shouldStoreTotalPriceSnapshotWhenBookingTickets() throws Exception {
    Event event = createEvent(100);
    String token = createUserAndGetToken();

    mockMvc.perform(post("/api/events/{id}/book", event.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"tickets": 5}
                """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.tickets").value(5))
        .andExpect(jsonPath("$.totalPrice").value(2500.00))
        .andExpect(jsonPath("$.status").value("CONFIRMED"));
}

@Test
void shouldReturnNotFoundWhenEventDoesNotExist() throws Exception {
    String token = createUserAndGetToken();

    mockMvc.perform(post("/api/events/{id}/book", 999999L)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"tickets": 2}
                """))
        .andExpect(status().isNotFound());
}

@Test
void shouldRejectBookingForPastEvent() throws Exception {
    Event event = eventRepository.save(new Event(
        "PAST-" + UUID.randomUUID(),
        "Past Event",
        "Delhi",
        "Technology",
        LocalDateTime.now().minusDays(1),
        new BigDecimal("500.00"),
        50
    ));

    String token = createUserAndGetToken();

    mockMvc.perform(post("/api/events/{id}/book", event.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"tickets": 2}
                """))
        .andExpect(status().isBadRequest());

    Event unchanged = eventRepository.findById(event.getId()).orElseThrow();
    assertEquals(50, unchanged.getAvailableSeats());
}

@Test
void shouldReturnMyBookings() throws Exception {
    Event event = createEvent(100);
    String token = createUserAndGetToken();

    // Create a booking first
    mockMvc.perform(post("/api/events/{id}/book", event.getId())
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"tickets": 2}
                """))
        .andExpect(status().isCreated());

    // Fetch the user's bookings
    mockMvc.perform(get("/api/bookings/me")
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].eventId").value(event.getId()))
        .andExpect(jsonPath("$[0].eventName").value(event.getName()))
        .andExpect(jsonPath("$[0].tickets").value(2))
        .andExpect(jsonPath("$[0].status").value("CONFIRMED"));
}


@Test
void shouldCancelBookingAndRestoreSeats() throws Exception {
    Event event = createEvent(100);
    String token = createUserAndGetToken();

    MvcResult bookingResult = mockMvc.perform(
            post("/api/events/{id}/book", event.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"tickets": 5}
                    """))
        .andExpect(status().isCreated())
        .andReturn();

    Integer bookingIdValue = JsonPath.read(
    bookingResult.getResponse().getContentAsString(), "$.id");

Long bookingId = bookingIdValue.longValue();

    mockMvc.perform(post("/api/bookings/{id}/cancel", bookingId)
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("CANCELLED"));

    Event updatedEvent = eventRepository.findById(event.getId()).orElseThrow();
    assertEquals(100, updatedEvent.getAvailableSeats());
}

@Test
void shouldRejectCancellationByAnotherUser() throws Exception {
    Event event = createEvent(100);
    String ownerToken = createUserAndGetToken();
    String anotherUserToken = createUserAndGetToken();

    MvcResult result = mockMvc.perform(
            post("/api/events/{id}/book", event.getId())
                .header("Authorization", "Bearer " + ownerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"tickets": 2}
                    """))
        .andExpect(status().isCreated())
        .andReturn();

    Integer id = JsonPath.read(
        result.getResponse().getContentAsString(), "$.id");

    mockMvc.perform(post("/api/bookings/{id}/cancel", id)
            .header("Authorization", "Bearer " + anotherUserToken))
        .andExpect(status().isForbidden());

    assertEquals(98, eventRepository.findById(event.getId())
            .orElseThrow().getAvailableSeats());
}

@Test
void shouldRejectCancellingSameBookingTwice() throws Exception {
    Event event = createEvent(100);
    String token = createUserAndGetToken();

    MvcResult result = mockMvc.perform(
            post("/api/events/{id}/book", event.getId())
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"tickets": 2}
                    """))
        .andExpect(status().isCreated())
        .andReturn();

    Integer id = JsonPath.read(
        result.getResponse().getContentAsString(), "$.id");

    mockMvc.perform(post("/api/bookings/{id}/cancel", id)
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk());

    mockMvc.perform(post("/api/bookings/{id}/cancel", id)
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isBadRequest());

    assertEquals(100, eventRepository.findById(event.getId())
            .orElseThrow().getAvailableSeats());
}

@Test
void shouldPreventDeletingEventWithBookingHistory() throws Exception {
    Event event = createEvent(100);

    String userToken = createUserAndGetToken();
    String adminToken = jwtService.generateToken(
            "admin-" + UUID.randomUUID() + "@example.com", "ADMIN");

    // Create a booking
    mockMvc.perform(post("/api/events/{id}/book", event.getId())
            .header("Authorization", "Bearer " + userToken)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {"tickets": 2}
                """))
        .andExpect(status().isCreated());

    // Admin attempts to delete the event
    mockMvc.perform(delete("/api/events/{id}", event.getId())
            .header("Authorization", "Bearer " + adminToken))
        .andExpect(status().isConflict());

    // Event must still exist
    assertTrue(eventRepository.existsById(event.getId()));
}
}
