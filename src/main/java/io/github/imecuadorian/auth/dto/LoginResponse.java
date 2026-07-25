package io.github.imecuadorian.auth.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        String username,
        String rol
) {
}

