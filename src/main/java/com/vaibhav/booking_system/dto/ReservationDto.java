package com.vaibhav.booking_system.dto;

import com.vaibhav.booking_system.entity.ReservationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
public class ReservationDto {
    private Long id;

    @NotNull(message = "Resource ID is required")
    private Long resourceId;

    private Long userId;
    private String username;
    private String resourceName;

    private ReservationStatus status = ReservationStatus.PENDING;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private BigDecimal price;

    private Instant startTime;
    private Instant endTime;
    private Instant createdAt;
    private Instant updatedAt;
}
