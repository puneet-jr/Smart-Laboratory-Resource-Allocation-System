package com.smartlab.core.simulation;

import com.smartlab.core.algorithm.AllocationPolicy;
import com.smartlab.core.algorithm.AllocationStrategies;
import com.smartlab.core.algorithm.UsageSnapshot;
import com.smartlab.core.domain.AllocationDecision;
import com.smartlab.core.domain.AllocationStatus;
import com.smartlab.core.domain.BookingRequest;
import com.smartlab.core.metrics.FairnessMetrics;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Executes every baseline over one immutable workload, allowing reproducible paper figures. */
public final class ExperimentRunner {
    public List<ExperimentResult> runAll(WorkloadSpec spec, UsageSnapshot usage, AllocationPolicy policy) {
        List<BookingRequest> workload = new SyntheticWorkloadGenerator().generate(spec);
        return List.of("FCFS", "STATIC_PRIORITY", "DFW-GPR").stream()
                .map(strategy -> run(strategy, spec.seed(), workload, usage, policy)).toList();
    }

    public ExperimentResult run(String strategy, long seed, List<BookingRequest> requests, UsageSnapshot usage,
                                AllocationPolicy policy) {
        long started = System.nanoTime();
        List<AllocationDecision> decisions = AllocationStrategies.forName(strategy, usage, policy)
                .allocate(requests, List.of(), usage);
        double latency = (System.nanoTime() - started) / 1_000_000.0;
        Map<java.util.UUID, BookingRequest> byId = requests.stream()
                .collect(Collectors.toMap(BookingRequest::requestId, Function.identity()));
        List<BookingRequest> accepted = decisions.stream().filter(d -> d.status() == AllocationStatus.ACCEPTED)
                .map(d -> byId.get(d.requestId())).toList();
        Map<java.util.UUID, Long> minutesByRequester = accepted.stream().collect(Collectors.groupingBy(
                BookingRequest::requesterId, Collectors.summingLong(r -> Duration.between(r.startsAt(), r.endsAt()).toMinutes())));
        double utilization = minutesByRequester.values().stream().mapToLong(Long::longValue).sum();
        double wait = accepted.stream().mapToLong(r -> Duration.between(requests.stream().map(BookingRequest::startsAt)
                .min(java.time.Instant::compareTo).orElse(r.startsAt()), r.startsAt()).toMinutes()).average().orElse(0);
        return new ExperimentResult(strategy, seed, requests.size(), accepted.size(), requests.size() - accepted.size(),
                requests.isEmpty() ? 0 : (double) accepted.size() / requests.size(), utilization, wait, latency,
                FairnessMetrics.jainsIndex(minutesByRequester.values()));
    }
}
