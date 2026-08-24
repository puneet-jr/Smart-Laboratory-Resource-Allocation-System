package com.smartlab.api.api.allocation;

import com.smartlab.api.domain.AllocationRun;
import com.smartlab.api.repository.AllocationRunRepository;
import com.smartlab.core.algorithm.AllocationPolicy;
import com.smartlab.core.simulation.ExperimentResult;
import com.smartlab.core.simulation.WorkloadSpec;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/allocation")
@PreAuthorize("hasRole('ADMIN')")
public class AllocationController {
    private final AllocationBatchService batch;
    private final AllocationExperimentService experiments;
    private final AllocationRunRepository runs;
    public AllocationController(AllocationBatchService batch, AllocationExperimentService experiments, AllocationRunRepository runs) {
        this.batch = batch; this.experiments = experiments; this.runs = runs;
    }
    @PostMapping("/batch")
    public List<com.smartlab.core.domain.AllocationDecision> allocate(Authentication actor, @Valid @RequestBody BatchRequest request) {
        return batch.allocate(request.strategy(), request.policy(), actor.getName());
    }
    @PostMapping("/experiments")
    public List<ExperimentResult> experiment(@Valid @RequestBody ExperimentRequest request) { return experiments.run(request.toSpec(), request.policy()); }
    @GetMapping("/runs") public List<AllocationRun> runs() { return runs.findAll(); }
    public record BatchRequest(@NotBlank String strategy, AllocationPolicy policy) {
        public AllocationPolicy policy() { return policy == null ? AllocationPolicy.DEFAULT : policy; }
    }
    public record ExperimentRequest(long seed, @Min(1) @Max(100000) int requestCount, @Min(1) int resourceCount,
                                    @Min(1) int requesterCount, Instant startsAt, @Min(1) int horizonMinutes,
                                    @Min(1) int minimumDurationMinutes, @Min(1) int maximumDurationMinutes,
                                    double incompatibleRate, AllocationPolicy policy) {
        WorkloadSpec toSpec() { return new WorkloadSpec(seed, requestCount, resourceCount, requesterCount,
                startsAt == null ? Instant.parse("2026-01-01T09:00:00Z") : startsAt, horizonMinutes, minimumDurationMinutes,
                maximumDurationMinutes, incompatibleRate); }
        public AllocationPolicy policy() { return policy == null ? AllocationPolicy.DEFAULT : policy; }
    }
}
