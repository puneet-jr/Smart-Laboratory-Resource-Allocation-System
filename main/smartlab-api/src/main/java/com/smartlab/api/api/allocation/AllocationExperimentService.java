package com.smartlab.api.api.allocation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlab.api.domain.AllocationRun;
import com.smartlab.api.repository.AllocationRunRepository;
import com.smartlab.core.algorithm.AllocationPolicy;
import com.smartlab.core.algorithm.UsageSnapshot;
import com.smartlab.core.simulation.ExperimentResult;
import com.smartlab.core.simulation.ExperimentRunner;
import com.smartlab.core.simulation.WorkloadSpec;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class AllocationExperimentService {
    private final AllocationRunRepository runs;
    private final ObjectMapper json;
    public AllocationExperimentService(AllocationRunRepository runs, ObjectMapper json) { this.runs = runs; this.json = json; }
    @Transactional
    public List<ExperimentResult> run(WorkloadSpec spec, AllocationPolicy policy) {
        List<ExperimentResult> results = new ExperimentRunner().runAll(spec, UsageSnapshot.EMPTY, policy);
        for (ExperimentResult result : results) runs.save(new AllocationRun(UUID.randomUUID(), result.strategy(), spec.seed(),
                stringify(policy), stringify(spec), stringify(result), Instant.now()));
        return results;
    }
    private String stringify(Object value) {
        try { return json.writeValueAsString(value); }
        catch (JsonProcessingException exception) { throw new IllegalStateException("Could not serialize reproducibility record", exception); }
    }
}
