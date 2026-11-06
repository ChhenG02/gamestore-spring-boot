package com.gamestore.auth.service;

import com.gamestore.auth.dto.CurrentUserResponse;
import com.gamestore.auth.dto.LoginRequest;
import com.gamestore.auth.dto.LoginResponse;
import com.gamestore.users.entity.User;
import com.gamestore.users.repository.UserRepository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private static final long ACCESS_TOKEN_TTL_MINUTES = 15;

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtEncoder jwtEncoder;

    public AuthService(
        AuthenticationManager authenticationManager,
        UserRepository userRepository,
        JwtEncoder jwtEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtEncoder = jwtEncoder;
    }

    // 1. Login
    public LoginResponse login(LoginRequest request) {

        String email = request.email()
            .trim()
            .toLowerCase(Locale.ROOT);

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    email,
                    request.password()
                )
            );
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            );
        }

        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
            ));

        Instant now = Instant.now();
        Instant expiresAt = now.plus(
            ACCESS_TOKEN_TTL_MINUTES,
            ChronoUnit.MINUTES
        );

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("gamestore-api")
            .issuedAt(now)
            .expiresAt(expiresAt)
            .subject(user.getId().toString())
            .claim("email", user.getEmail())
            .claim("roles", List.of(user.getRole().name()))
            .build();

        String accessToken = jwtEncoder.encode(
            JwtEncoderParameters.from(claims)
        ).getTokenValue();

        return new LoginResponse(
            accessToken,
            "Bearer",
            ACCESS_TOKEN_TTL_MINUTES * 60,
            new LoginResponse.AuthenticatedUser(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name()
            )
        );
    }

    // 2. Get current authenticated user
    public CurrentUserResponse getCurrentUser(String userId) {

        UUID id;

        try {
            id = UUID.fromString(userId);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid authentication"
            );
        }

        User user = userRepository.findById(id)
            .filter(u -> u.getStatus().name().equals("ACTIVE"))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "User not found or inactive"
            ));

        return new CurrentUserResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole(),
            user.getStatus()
        );
    }
}