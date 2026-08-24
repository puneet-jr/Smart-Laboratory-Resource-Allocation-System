package com.smartlab.core.algorithm;

public final class StaticPriorityAllocationStrategy extends WeightedIntervalAllocationStrategy {
    public StaticPriorityAllocationStrategy() {
        super("STATIC_PRIORITY", request -> request.priorityClass().weight());
    }
}
