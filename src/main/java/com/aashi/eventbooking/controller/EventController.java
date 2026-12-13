
package com.aashi.eventbooking.controller;

import com.aashi.eventbooking.dto.CreateEventRequest;
import com.aashi.eventbooking.entity.Event;
import com.aashi.eventbooking.service.EventService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import com.aashi.eventbooking.dto.AddSeatsRequest;

import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    public ResponseEntity<Event> createEvent(
            @Valid @RequestBody CreateEventRequest request) {

        Event createdEvent = eventService.createEvent(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdEvent);
    }


@GetMapping
public ResponseEntity<org.springframework.data.domain.Page<Event>> getUpcomingEvents(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {

    return ResponseEntity.ok(
        eventService.getUpcomingEvents(page, size)
    );
}

@GetMapping("/search")
public ResponseEntity<Page<Event>> searchEvents(
        @RequestParam(required = false) String name,
        @RequestParam(required = false) String venue,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) LocalDateTime dateFrom,
        @RequestParam(required = false) LocalDateTime dateTo,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {

    return ResponseEntity.ok(
        eventService.searchEvents(
            name, venue, category,
            dateFrom, dateTo,
            minPrice, maxPrice,
            page, size
        )
    );
}
 
@PutMapping("/{id}")
public ResponseEntity<Event> updateEvent(
        @PathVariable Long id,
        @Valid @RequestBody CreateEventRequest request) {

    Event updatedEvent = eventService.updateEvent(id, request);

    return ResponseEntity.ok(updatedEvent);
}

@PostMapping("/{id}/add-seats")
public ResponseEntity<Event> addSeats(
        @PathVariable Long id,
        @Valid @RequestBody AddSeatsRequest request) {

    Event updatedEvent = eventService.addSeats(id, request.seats());

    return ResponseEntity.ok(updatedEvent);
}
@DeleteMapping("/{id}")
public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
    eventService.deleteEvent(id);
    return ResponseEntity.noContent().build();
}
}
