package com.laura.habit_tracker.dto.auth;

public record LoginResponse(
    String token,
    String username
) {
}