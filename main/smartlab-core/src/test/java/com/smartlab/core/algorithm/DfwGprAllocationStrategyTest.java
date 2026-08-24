package com.smartlab.core.algorithm;

import com.smartlab.core.domain.AllocationStatus;
import com.smartlab.core.domain.BookingRequest;
import com.smartlab.core.domain.PriorityClass;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DfwGprAllocationStrategyTest {
    @Test
    void choosesHigherTotalValueNonOverlappingSchedule() {
        UUID resource = UUID.randomUUID();
        UUID heavilyUsedRequester = UUID.randomUUID();
        BookingRequest longLowValue = request(resource, heavilyUsedRequester, PriorityClass.SELF_STUDY, 0, 120);
        BookingRequest firstProject = request(resource, UUID.randomUUID(), PriorityClass.STUDENT_PROJECT, 0, 60);
        BookingRequest secondProject = request(resource, UUID.randomUUID(), PriorityClass.STUDENT_PROJECT, 60, 120);

        var decisions = new DfwGprAllocationStrategy(new UsageSnapshot(Map.of(heavilyUsedRequester, 500L)))
                .allocate(List.of(longLowValue, firstProject, secondProject), List.of(), UsageSnapshot.EMPTY);

        assertEquals(AllocationStatus.REJECTED_CONFLICT, decisions.get(0).status());
        assertEquals(AllocationStatus.ACCEPTED, decisions.get(1).status());
        assertEquals(AllocationStatus.ACCEPTED, decisions.get(2).status());
    }

    private BookingRequest request(UUID resource, UUID requester, PriorityClass priority, long startMinutes, long endMinutes) {
        Instant baseline = Instant.parse("2026-01-01T09:00:00Z");
        return new BookingRequest(UUID.randomUUID(), resource, requester, UUID.randomUUID(), priority,
                baseline.plusSeconds(startMinutes * 60), baseline.plusSeconds(endMinutes * 60), true, "Test");
    }
}
