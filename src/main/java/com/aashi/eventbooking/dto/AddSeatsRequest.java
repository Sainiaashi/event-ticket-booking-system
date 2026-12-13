
package com.aashi.eventbooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AddSeatsRequest(

    @NotNull(message = "Number of seats is required")
    @Min(value = 1, message = "At least one seat must be added")
    Integer seats

) {}
