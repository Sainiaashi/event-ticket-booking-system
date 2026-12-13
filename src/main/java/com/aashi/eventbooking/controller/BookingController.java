
package com.aashi.eventbooking.controller;

import com.aashi.eventbooking.dto.BookingResponse;
import com.aashi.eventbooking.dto.BookTicketsRequest;
import com.aashi.eventbooking.service.BookingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/events")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/{id}/book")
    public ResponseEntity<BookingResponse> bookTickets(
            @PathVariable Long id,
            @Valid @RequestBody BookTicketsRequest request,
            Authentication authentication) {

        BookingResponse booking = bookingService.bookTickets(
            id,
            request.tickets(),
            authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
    }
}
