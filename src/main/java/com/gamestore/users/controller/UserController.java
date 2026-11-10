
package com.gamestore.users.controller;

import com.gamestore.users.dto.*;
import com.gamestore.users.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.gamestore.common.dto.ApiSuccessResponse;
import java.time.Instant;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // GET ALL USERS
    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userService.findAll();
    }

    // GET USER BY ID
    @GetMapping("/{id}")
    public UserResponse getUser(
        @PathVariable UUID id
    ) {
        return userService.findById(id);
    }

    // CREATE CASHIER
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createCashier(
        @Valid @RequestBody CreateCashierRequest request
    ) {
        return userService.createCashier(request);
    }

    // UPDATE CASHIER
    @PatchMapping("/{id}")
    public UserResponse updateUser(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateUserRequest request
    ) {
        return userService.update(id, request);
    }

    // UPDATE STATUS
    @PatchMapping("/{id}/status")
    public UserResponse updateStatus(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        return userService.updateStatus(id, request);
    }

// RESET CASHIER PASSWORD
    @PatchMapping("/{id}/password")
    public ResponseEntity<ApiSuccessResponse> resetPassword(
        @PathVariable UUID id,
        @Valid @RequestBody ResetPasswordRequest request
    ) {
        userService.resetPassword(id, request);

        return ResponseEntity.ok(
            new ApiSuccessResponse(
                200,
                "Password updated successfully.",
                Instant.now()
            )
        );
    }
}
