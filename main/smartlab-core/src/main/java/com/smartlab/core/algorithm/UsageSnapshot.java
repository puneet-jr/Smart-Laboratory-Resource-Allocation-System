package com.smartlab.core.algorithm;

import java.util.Map;
import java.util.UUID;

public record UsageSnapshot(Map<UUID, Long> requesterMinutes) {
    public static final UsageSnapshot EMPTY = new UsageSnapshot(Map.of());

    public UsageSnapshot {
        requesterMinutes = Map.copyOf(requesterMinutes);
    }

    public long usageFor(UUID requesterId) {
        return requesterMinutes.getOrDefault(requesterId, 0L);
    }

    public long maximumUsage() {
        return requesterMinutes.values().stream().mapToLong(Long::longValue).max().orElse(0L);
    }
}
