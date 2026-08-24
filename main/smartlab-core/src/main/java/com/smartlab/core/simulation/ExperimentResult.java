package com.smartlab.core.simulation;

public record ExperimentResult(String strategy, long seed, int requested, int accepted, int rejected,
                               double acceptanceRate, double utilizationMinutes, double averageWaitMinutes,
                               double allocationLatencyMillis, double jainsFairnessIndex) { }
