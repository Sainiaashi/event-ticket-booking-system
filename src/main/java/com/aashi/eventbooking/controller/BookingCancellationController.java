
package com.aashi.eventbooking.controller;

import com.aashi.eventbooking.dto.BookingResponse;
import com.aashi.eventbooking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingCancellationController {

    private final BookingService bookingService;

    public BookingCancellationController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                bookingService.cancelBooking(id, authentication.getName()));
    }
}
