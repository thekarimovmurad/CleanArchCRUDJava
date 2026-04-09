package com.MyApp.productapi.application.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
public record ProductResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        Integer quantity,
        Instant createdAt,
        Instant updatedAt,
        Long version
) {}