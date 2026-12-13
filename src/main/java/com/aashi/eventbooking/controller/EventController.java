
package com.aashi.eventbooking.controller;

import com.aashi.eventbooking.dto.CreateEventRequest;
import com.aashi.eventbooking.entity.Event;
import com.aashi.eventbooking.service.EventService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

}
