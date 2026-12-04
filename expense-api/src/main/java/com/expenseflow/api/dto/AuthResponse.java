package com.expenseflow.api.dto;

/** What a successful sign-in returns: the bearer token and who it belongs to. */
public record AuthResponse(String token, long expiresIn, String email, String name) {
}
