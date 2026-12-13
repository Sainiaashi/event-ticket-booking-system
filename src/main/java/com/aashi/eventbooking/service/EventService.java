
package com.aashi.eventbooking.service;

import com.aashi.eventbooking.dto.CreateEventRequest;
import com.aashi.eventbooking.entity.Event;
import com.aashi.eventbooking.repository.EventRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional
    public Event createEvent(CreateEventRequest request) {

        String eventCode = request.eventCode().trim().toUpperCase();

        if (eventRepository.existsByEventCode(eventCode)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Event code already exists"
            );
        }

        Event event = new Event(
            eventCode,
            request.name().trim(),
            request.venue().trim(),
            request.category().trim(),
            request.dateTime(),
            request.ticketPrice(),
            request.availableSeats()
        );

        return eventRepository.save(event);
    }
}
