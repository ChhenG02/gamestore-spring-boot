package com.gamestore.common.dto;

import java.time.Instant;

public record ApiSuccessResponse(
    int status,
    String message,
    Instant timestamp
) {}