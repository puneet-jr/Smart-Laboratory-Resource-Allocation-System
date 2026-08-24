package com.smartlab.core.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record BookingInterval(UUID resourceId, Instant startsAt, Instant endsAt) {
    public BookingInterval {
        Objects.requireNonNull(resourceId, "resourceId is required");
        Objects.requireNonNull(startsAt, "startsAt is required");
        Objects.requireNonNull(endsAt, "endsAt is required");
        if (!endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("endsAt must be after startsAt");
        }
    }

    public boolean overlaps(BookingRequest request) {
        return resourceId.equals(request.resourceId())
                && startsAt.isBefore(request.endsAt())
                && request.startsAt().isBefore(endsAt);
    }

    public boolean overlaps(BookingInterval other) {
        return resourceId.equals(other.resourceId)
                && startsAt.isBefore(other.endsAt)
                && other.startsAt.isBefore(endsAt);
    }
}
