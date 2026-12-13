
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

import java.math.BigDecimal;
import java.util.Locale;
import com.aashi.eventbooking.repository.BookingRepository;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;

    public EventService(EventRepository eventRepository,
    BookingRepository bookingRepository) {
        this.eventRepository = eventRepository;
        this.bookingRepository=bookingRepository;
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

@Transactional(readOnly = true)
public Page<Event> searchEvents(
        String name,
        String venue,
        String category,
        LocalDateTime dateFrom,
        LocalDateTime dateTo,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        int page,
        int size) {

    if (page < 0 || size < 1 || size > 100) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Invalid pagination parameters"
        );
    }

    if (dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo)) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Start date cannot be after end date"
        );
    }

    if (minPrice != null && minPrice.signum() < 0 ||
        maxPrice != null && maxPrice.signum() < 0) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Price filters cannot be negative"
        );
    }

    if (minPrice != null && maxPrice != null &&
        minPrice.compareTo(maxPrice) > 0) {
        throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "Minimum price cannot exceed maximum price"
        );
    }

    Pageable pageable = PageRequest.of(
        page,
        size,
        Sort.by(Sort.Direction.ASC, "dateTime")
    );

    return eventRepository.searchUpcomingEvents(
        normalize(name),
        normalize(venue),
        normalize(category),
        dateFrom,
        dateTo,
        minPrice,
        maxPrice,
        LocalDateTime.now(),
        pageable
    );
}

private String normalize(String value) {
    if (value == null || value.isBlank()) {
        return null;
    }
    return value.trim().toLowerCase(Locale.ROOT);
}
 
 @Transactional
public Event updateEvent(Long id, CreateEventRequest request) {

    Event event = eventRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Event not found"
        ));

    String eventCode = request.eventCode().trim().toUpperCase();

    if (eventRepository.existsByEventCodeAndIdNot(eventCode, id)) {
        throw new ResponseStatusException(
            HttpStatus.CONFLICT,
            "Event code already exists"
        );
    }

    event.updateDetails(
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
@Transactional
public Event addSeats(Long id, Integer seats) {

    Event event = eventRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Event not found"
        ));

    event.addSeats(seats);

    return eventRepository.save(event);
}

@Transactional
public void deleteEvent(Long id) {

    Event event = eventRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Event not found"));

    if (bookingRepository.existsByEventId(id)) {
        throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot delete an event with booking history");
    }

    eventRepository.delete(event);
}
}
