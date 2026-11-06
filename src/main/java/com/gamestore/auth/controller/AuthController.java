package com.gamestore.auth.controller;

import com.gamestore.auth.dto.CurrentUserResponse;
import com.gamestore.auth.dto.LoginRequest;
import com.gamestore.auth.dto.LoginResponse;
import com.gamestore.auth.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/v1/auth/login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
        @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }

    // GET /api/v1/auth/me
    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> getCurrentUser(
        @AuthenticationPrincipal Jwt jwt
    ) {
        CurrentUserResponse response =
            authService.getCurrentUser(jwt.getSubject());

        return ResponseEntity.ok(response);
    }

    // POST /api/v1/auth/logout
    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {

        // Stateless JWT: the client must clear its stored token.
        return ResponseEntity.noContent().build();
    }
}