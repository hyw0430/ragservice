package com.enterprise.rag.controller.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
