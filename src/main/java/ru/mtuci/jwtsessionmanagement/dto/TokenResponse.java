package ru.mtuci.jwtsessionmanagement.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}