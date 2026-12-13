
package com.aashi.eventbooking.service;

import com.aashi.eventbooking.dto.BookingResponse;
import com.aashi.eventbooking.entity.Booking;
import com.aashi.eventbooking.entity.Event;
import com.aashi.eventbooking.entity.User;
import com.aashi.eventbooking.repository.BookingRepository;
import com.aashi.eventbooking.repository.EventRepository;
import com.aashi.eventbooking.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BookingResponse bookTickets(
            Long eventId, Integer tickets, String email) {

        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "User not found"
            ));

        Event event = eventRepository.findByIdForUpdate(eventId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Event not found"
            ));

        if (!event.getDateTime().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Cannot book an event that has already started"
            );
        }

        if (tickets > event.getAvailableSeats()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Not enough seats available"
            );
        }

        BigDecimal totalPrice = event.getTicketPrice()
            .multiply(BigDecimal.valueOf(tickets));

        event.addSeats(-tickets);

        Booking booking = new Booking(
            user, event, tickets, totalPrice
        );

        eventRepository.save(event);
        Booking savedBooking = bookingRepository.save(booking);

        return BookingResponse.from(savedBooking);
    }

    @Transactional(readOnly = true)
public List<BookingResponse> getMyBookings(String email) {
    return bookingRepository
            .findByUser_EmailOrderByBookingTimeDesc(email)
            .stream()
            .map(BookingResponse::from)
            .toList();
}

@Transactional
public BookingResponse cancelBooking(Long bookingId, String email) {

    Booking booking = bookingRepository.findByIdForUpdate(bookingId)
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Booking not found"));

    if (!booking.getUser().getEmail().equals(email)) {
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "You cannot cancel another user's booking");
    }

    if (!"CONFIRMED".equals(booking.getStatus())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Booking is already cancelled");
    }

    Event event = eventRepository.findByIdForUpdate(booking.getEvent().getId())
            .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Event not found"));

    if (!event.getDateTime().isAfter(LocalDateTime.now())) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Cannot cancel after event has started");
    }

    event.addSeats(booking.getTickets());
    booking.cancel();

    eventRepository.save(event);
    bookingRepository.save(booking);

    return BookingResponse.from(booking);
}
}
