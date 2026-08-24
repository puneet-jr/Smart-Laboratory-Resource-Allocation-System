package com.smartlab.core.algorithm;

import com.smartlab.core.domain.AllocationDecision;
import com.smartlab.core.domain.AllocationStatus;
import com.smartlab.core.domain.BookingInterval;
import com.smartlab.core.domain.BookingRequest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

/** Selects the maximum-value non-overlapping set independently for every resource. */
public class WeightedIntervalAllocationStrategy implements AllocationStrategy {
    private final String name;
    private final ToDoubleFunction<BookingRequest> scoreFunction;

    public WeightedIntervalAllocationStrategy(String name, ToDoubleFunction<BookingRequest> scoreFunction) {
        this.name = name;
        this.scoreFunction = scoreFunction;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public List<AllocationDecision> allocate(List<BookingRequest> requests, List<BookingInterval> existingBookings,
                                             UsageSnapshot usageSnapshot) {
        List<AllocationDecision> decisions = new ArrayList<>();
        List<BookingRequest> eligible = new ArrayList<>();
        for (BookingRequest request : requests) {
            if (!request.equipmentCompatible()) {
                decisions.add(new AllocationDecision(request.requestId(), AllocationStatus.REJECTED_INCOMPATIBLE, 0,
                        "Resource prerequisites are not met"));
            } else if (existingBookings.stream().anyMatch(booking -> booking.overlaps(request))) {
                decisions.add(new AllocationDecision(request.requestId(), AllocationStatus.REJECTED_CONFLICT, 0,
                        "Conflicts with a confirmed booking"));
            } else {
                eligible.add(request);
            }
        }

        Set<UUID> accepted = new HashSet<>();
        Map<UUID, List<BookingRequest>> byResource = eligible.stream()
                .collect(Collectors.groupingBy(BookingRequest::resourceId));
        for (List<BookingRequest> resourceRequests : byResource.values()) {
            accepted.addAll(selectOptimal(resourceRequests));
        }
        for (BookingRequest request : eligible) {
            double score = scoreFunction.applyAsDouble(request);
            boolean selected = accepted.contains(request.requestId());
            decisions.add(new AllocationDecision(request.requestId(),
                    selected ? AllocationStatus.ACCEPTED : AllocationStatus.REJECTED_CONFLICT,
                    score, selected ? "Selected by weighted interval scheduling" : "Lower total allocation value"));
        }
        return decisions;
    }

    private Set<UUID> selectOptimal(List<BookingRequest> requests) {
        List<BookingRequest> sorted = requests.stream()
                .sorted(Comparator.comparing(BookingRequest::endsAt).thenComparing(BookingRequest::startsAt))
                .toList();
        int n = sorted.size();
        double[] value = new double[n + 1];
        boolean[] include = new boolean[n + 1];
        int[] predecessor = new int[n + 1];

        for (int i = 1; i <= n; i++) {
            BookingRequest current = sorted.get(i - 1);
            predecessor[i] = findPredecessor(sorted, i - 1);
            double withCurrent = scoreFunction.applyAsDouble(current) + value[predecessor[i] + 1];
            double withoutCurrent = value[i - 1];
            include[i] = withCurrent > withoutCurrent;
            value[i] = Math.max(withCurrent, withoutCurrent);
        }

        Set<UUID> selected = new HashSet<>();
        for (int i = n; i > 0;) {
            if (include[i]) {
                selected.add(sorted.get(i - 1).requestId());
                i = predecessor[i] + 1;
            } else {
                i--;
            }
        }
        return selected;
    }

    private int findPredecessor(List<BookingRequest> sorted, int currentIndex) {
        for (int index = currentIndex - 1; index >= 0; index--) {
            if (!sorted.get(index).endsAt().isAfter(sorted.get(currentIndex).startsAt())) {
                return index;
            }
        }
        return -1;
    }
}
