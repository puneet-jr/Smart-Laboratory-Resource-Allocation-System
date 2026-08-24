package com.smartlab.core.algorithm;

/** Versioned, serializable-by-fields policy input used by production allocation and experiments. */
public record AllocationPolicy(double fairnessWeight, double equipmentFitBonus, double conflictPenalty) {
    public static final AllocationPolicy DEFAULT = new AllocationPolicy(30.0, 15.0, 0.0);

    public AllocationPolicy {
        if (fairnessWeight < 0 || equipmentFitBonus < 0 || conflictPenalty < 0) {
            throw new IllegalArgumentException("Allocation policy weights must be non-negative");
        }
    }
}
