
package com.aashi.eventbooking.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateEventRequest(

    @NotBlank(message = "Event code is required")
    String eventCode,

    @NotBlank(message = "Event name is required")
    String name,

    @NotBlank(message = "Venue is required")
    String venue,

    @NotBlank(message = "Category is required")
    String category,

    @NotNull(message = "Event date and time are required")
    @Future(message = "Event date and time must be in the future")
    LocalDateTime dateTime,

    @NotNull(message = "Ticket price is required")
    @DecimalMin(value = "0.00", message = "Ticket price cannot be negative")
    @Digits(integer = 8, fraction = 2)
    BigDecimal ticketPrice,

    @NotNull(message = "Available seats are required")
    @Min(value = 0, message = "Available seats cannot be negative")
    Integer availableSeats

) {}
