
package com.aashi.eventbooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BookTicketsRequest(
    @NotNull(message = "Ticket quantity is required")
    @Min(value = 1, message = "At least one ticket must be booked")
    Integer tickets
) {}
