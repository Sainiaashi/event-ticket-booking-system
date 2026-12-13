
package com.aashi.eventbooking.dto;

import com.aashi.eventbooking.entity.Booking;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BookingResponse(
    Long id,
    Long eventId,
    String eventName,
    Integer tickets,
    BigDecimal totalPrice,
    LocalDateTime bookingTime,
    String status
) {
    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
            booking.getId(),
            booking.getEvent().getId(),
            booking.getEvent().getName(),
            booking.getTickets(),
            booking.getTotalPrice(),
            booking.getBookingTime(),
            booking.getStatus()
        );
    }
}
