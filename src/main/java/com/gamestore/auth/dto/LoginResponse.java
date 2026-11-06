
package com.gamestore.auth.dto;

import java.util.UUID;

public record LoginResponse(
    String accessToken,
    String tokenType,
    long expiresIn,
    AuthenticatedUser user
) {

    public record AuthenticatedUser(
        UUID id,
        String fullName,
        String email,
        String role
    ) {}
}
