package com.smartlab.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "allocation_runs")
public class AllocationRun {
    @Id private UUID id;
    @Column(nullable = false) private String strategy;
    @Column(nullable = false) private long seed;
    @Column(name = "policy_json", nullable = false, columnDefinition = "text") private String policyJson;
    @Column(name = "workload_json", nullable = false, columnDefinition = "text") private String workloadJson;
    @Column(name = "result_json", nullable = false, columnDefinition = "text") private String resultJson;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected AllocationRun() { }
    public AllocationRun(UUID id, String strategy, long seed, String policyJson, String workloadJson, String resultJson, Instant createdAt) {
        this.id = id; this.strategy = strategy; this.seed = seed; this.policyJson = policyJson; this.workloadJson = workloadJson; this.resultJson = resultJson; this.createdAt = createdAt;
    }
    public UUID getId() { return id; }
    public String getStrategy() { return strategy; }
    public long getSeed() { return seed; }
    public String getPolicyJson() { return policyJson; }
    public String getWorkloadJson() { return workloadJson; }
    public String getResultJson() { return resultJson; }
    public Instant getCreatedAt() { return createdAt; }
}
