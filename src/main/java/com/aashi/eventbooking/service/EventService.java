
package com.aashi.eventbooking.service;

import com.aashi.eventbooking.dto.CreateEventRequest;
import com.aashi.eventbooking.entity.Event;
import com.aashi.eventbooking.repository.EventRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.time.LocalDateTime;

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


@Transactional(readOnly = true)
public Page<Event> getUpcomingEvents(int page, int size) {

    if (page < 0) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Page number cannot be negative"
        );
    }

    if (size < 1 || size > 100) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Page size must be between 1 and 100"
        );
    }

    Pageable pageable = PageRequest.of(
        page,
        size,
        Sort.by(Sort.Direction.ASC, "dateTime")
    );

    return eventRepository.findUpcomingEvents(
        LocalDateTime.now(),
        pageable
    );
}

}
