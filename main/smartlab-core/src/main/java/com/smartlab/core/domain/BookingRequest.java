package com.smartlab.core.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.io.Serializable;

public record BookingRequest(
        UUID requestId,
        UUID resourceId,
        UUID requesterId,
        UUID departmentId,
        PriorityClass priorityClass,
        Instant startsAt,
        Instant endsAt,
        boolean equipmentCompatible,
        String purpose) implements Serializable {

    public BookingRequest {
        Objects.requireNonNull(requestId, "requestId is required");
        Objects.requireNonNull(resourceId, "resourceId is required");
        Objects.requireNonNull(requesterId, "requesterId is required");
        Objects.requireNonNull(departmentId, "departmentId is required");
        Objects.requireNonNull(priorityClass, "priorityClass is required");
        Objects.requireNonNull(startsAt, "startsAt is required");
        Objects.requireNonNull(endsAt, "endsAt is required");
        if (!endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("endsAt must be after startsAt");
        }
    }
}
