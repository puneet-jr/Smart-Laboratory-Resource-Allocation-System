package com.smartlab.core.algorithm;

import com.smartlab.core.domain.AllocationDecision;
import com.smartlab.core.domain.BookingInterval;
import com.smartlab.core.domain.BookingRequest;

import java.util.List;

public interface AllocationStrategy {
    String name();

    List<AllocationDecision> allocate(List<BookingRequest> requests, List<BookingInterval> existingBookings,
                                      UsageSnapshot usageSnapshot);
}
