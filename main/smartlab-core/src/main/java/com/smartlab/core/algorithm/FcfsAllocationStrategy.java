package com.smartlab.core.algorithm;

import com.smartlab.core.domain.AllocationDecision;
import com.smartlab.core.domain.AllocationStatus;
import com.smartlab.core.domain.BookingInterval;
import com.smartlab.core.domain.BookingRequest;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Deliberately simple chronological baseline for experimental comparison. */
public final class FcfsAllocationStrategy implements AllocationStrategy {
    @Override
    public String name() {
        return "FCFS";
    }

    @Override
    public List<AllocationDecision> allocate(List<BookingRequest> requests, List<BookingInterval> existingBookings,
                                             UsageSnapshot usageSnapshot) {
        List<BookingInterval> occupied = new ArrayList<>(existingBookings);
        List<AllocationDecision> decisions = new ArrayList<>();
        for (BookingRequest request : requests.stream().sorted(Comparator.comparing(BookingRequest::startsAt)).toList()) {
            if (!request.equipmentCompatible()) {
                decisions.add(new AllocationDecision(request.requestId(), AllocationStatus.REJECTED_INCOMPATIBLE, 0,
                        "Resource prerequisites are not met"));
            } else if (occupied.stream().anyMatch(interval -> interval.overlaps(request))) {
                decisions.add(new AllocationDecision(request.requestId(), AllocationStatus.REJECTED_CONFLICT, 0,
                        "FCFS conflict"));
            } else {
                occupied.add(new BookingInterval(request.resourceId(), request.startsAt(), request.endsAt()));
                decisions.add(new AllocationDecision(request.requestId(), AllocationStatus.ACCEPTED, 0,
                        "Accepted in arrival order"));
            }
        }
        return decisions;
    }
}
