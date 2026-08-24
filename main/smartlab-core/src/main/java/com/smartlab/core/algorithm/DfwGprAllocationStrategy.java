package com.smartlab.core.algorithm;

import com.smartlab.core.domain.BookingRequest;

public final class DfwGprAllocationStrategy extends WeightedIntervalAllocationStrategy {
    public DfwGprAllocationStrategy(UsageSnapshot usageSnapshot) {
        this(usageSnapshot, AllocationPolicy.DEFAULT);
    }

    public DfwGprAllocationStrategy(UsageSnapshot usageSnapshot, AllocationPolicy policy) {
        super("DFW-GPR", request -> AllocationScorer.score(request, usageSnapshot, policy));
    }
}
