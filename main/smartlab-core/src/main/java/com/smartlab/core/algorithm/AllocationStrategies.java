package com.smartlab.core.algorithm;

/** Central strategy factory so the API and experiment runner use exactly the same policy. */
public final class AllocationStrategies {
    private AllocationStrategies() { }

    public static AllocationStrategy forName(String strategy, UsageSnapshot usage, AllocationPolicy policy) {
        return switch (strategy) {
            case "FCFS" -> new FcfsAllocationStrategy();
            case "STATIC_PRIORITY" -> new StaticPriorityAllocationStrategy();
            case "DFW-GPR" -> new DfwGprAllocationStrategy(usage, policy);
            default -> throw new IllegalArgumentException("Unknown allocation strategy: " + strategy);
        };
    }
}
