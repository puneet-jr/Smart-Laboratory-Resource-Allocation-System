package com.smartlab.core.simulation;

import java.time.Instant;

public record WorkloadSpec(long seed, int requestCount, int resourceCount, int requesterCount,
                           Instant startsAt, int horizonMinutes, int minimumDurationMinutes,
                           int maximumDurationMinutes, double incompatibleRate) {
    public WorkloadSpec {
        if (requestCount < 1 || resourceCount < 1 || requesterCount < 1 || horizonMinutes < 1
                || minimumDurationMinutes < 1 || maximumDurationMinutes < minimumDurationMinutes
                || incompatibleRate < 0 || incompatibleRate > 1) {
            throw new IllegalArgumentException("Invalid synthetic workload specification");
        }
    }
}
