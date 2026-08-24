package com.smartlab.core.metrics;

import java.util.Collection;

public final class FairnessMetrics {
    private FairnessMetrics() {
    }

    /** Jain's fairness index: 1 is perfectly equal, 0 is maximally unequal. */
    public static double jainsIndex(Collection<Long> allocations) {
        if (allocations.isEmpty()) {
            return 1.0;
        }
        double sum = allocations.stream().mapToDouble(Long::doubleValue).sum();
        double squaredSum = allocations.stream().mapToDouble(value -> (double) value * value).sum();
        return squaredSum == 0 ? 1.0 : (sum * sum) / (allocations.size() * squaredSum);
    }
}
