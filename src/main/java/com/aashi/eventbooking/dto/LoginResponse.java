
package com.aashi.eventbooking.dto;

public record LoginResponse(
    String token,
    String tokenType,
    UserResponse user
) {}
