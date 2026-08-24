package com.smartlab.core.algorithm;

import com.smartlab.core.domain.BookingRequest;

public final class AllocationScorer {
    private AllocationScorer() {
    }

    public static double score(BookingRequest request, UsageSnapshot usageSnapshot) {
        return score(request, usageSnapshot, AllocationPolicy.DEFAULT);
    }

    public static double score(BookingRequest request, UsageSnapshot usageSnapshot, AllocationPolicy policy) {
        long maxUsage = usageSnapshot.maximumUsage();
        double fairnessBonus = maxUsage == 0 ? policy.fairnessWeight()
                : policy.fairnessWeight() * (1.0 - ((double) usageSnapshot.usageFor(request.requesterId()) / maxUsage));
        double equipmentFit = request.equipmentCompatible() ? policy.equipmentFitBonus() : 0.0;
        return request.priorityClass().weight() + fairnessBonus + equipmentFit - policy.conflictPenalty();
    }
}
