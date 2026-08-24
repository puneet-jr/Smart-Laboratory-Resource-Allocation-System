package com.smartlab.api.api;

import com.smartlab.api.domain.PriorityClass;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record BookingCreateRequest(@NotNull UUID resourceItemId, @NotNull @Future Instant requestedStart,
                                   @NotNull @Future Instant requestedEnd, @NotNull PriorityClass priorityClass,
                                   @NotBlank String purpose) {
    public BookingCreateRequest {
        if (requestedStart != null && requestedEnd != null && !requestedEnd.isAfter(requestedStart)) {
            throw new IllegalArgumentException("requestedEnd must be after requestedStart");
        }
    }
}
