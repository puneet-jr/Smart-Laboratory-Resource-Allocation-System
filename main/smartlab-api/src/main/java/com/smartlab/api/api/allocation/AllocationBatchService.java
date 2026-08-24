package com.smartlab.api.api.allocation;

import com.smartlab.api.api.concurrent.BookingConfirmationService;
import com.smartlab.api.api.lifecycle.BookingLifecycleService;
import com.smartlab.api.domain.BookingRequest;
import com.smartlab.api.domain.BookingRequestStatus;
import com.smartlab.api.domain.PriorityClass;
import com.smartlab.api.domain.UsageLog;
import com.smartlab.api.repository.BookingRequestRepository;
import com.smartlab.api.repository.UsageLogRepository;
import com.smartlab.core.algorithm.AllocationPolicy;
import com.smartlab.core.algorithm.AllocationStrategies;
import com.smartlab.core.algorithm.UsageSnapshot;
import com.smartlab.core.domain.AllocationDecision;
import com.smartlab.core.domain.BookingInterval;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Applies a policy to the current pending queue; final confirmation still uses the DB-backed conflict pipeline. */
@Service
public class AllocationBatchService {
    private final BookingRequestRepository bookings;
    private final UsageLogRepository usageLogs;
    private final BookingConfirmationService confirmations;
    private final BookingLifecycleService lifecycle;
    public AllocationBatchService(BookingRequestRepository bookings, UsageLogRepository usageLogs,
                                  BookingConfirmationService confirmations, BookingLifecycleService lifecycle) {
        this.bookings = bookings; this.usageLogs = usageLogs; this.confirmations = confirmations; this.lifecycle = lifecycle;
    }

    @Transactional
    public List<AllocationDecision> allocate(String strategy, AllocationPolicy policy, String actorEmail) {
        List<BookingRequest> pending = bookings.findByStatus(BookingRequestStatus.PENDING);
        UsageSnapshot usage = usageSnapshot();
        List<com.smartlab.core.domain.BookingRequest> requests = pending.stream().map(this::toCore).toList();
        List<BookingInterval> active = activeIntervals();
        List<AllocationDecision> decisions = AllocationStrategies.forName(strategy, usage, policy).allocate(requests, active, usage);
        Map<UUID, BookingRequest> byId = pending.stream().collect(Collectors.toMap(BookingRequest::getId, booking -> booking));
        for (AllocationDecision decision : decisions) {
            BookingRequest booking = byId.get(decision.requestId());
            if (decision.status() == com.smartlab.core.domain.AllocationStatus.ACCEPTED) {
                try {
                    confirmations.confirm(booking.getId(), actorEmail);
                } catch (RuntimeException conflict) {
                    lifecycle.addToWaitlist(booking, decision.score());
                }
            } else {
                lifecycle.addToWaitlist(booking, decision.score());
            }
        }
        return decisions;
    }

    private List<BookingInterval> activeIntervals() {
        return java.util.stream.Stream.concat(bookings.findByStatus(BookingRequestStatus.CONFIRMED).stream(),
                        bookings.findByStatus(BookingRequestStatus.CHECKED_IN).stream())
                .map(booking -> new BookingInterval(booking.getResourceItem().getId(), booking.getRequestedStart(), booking.getRequestedEnd())).toList();
    }
    private UsageSnapshot usageSnapshot() {
        Map<UUID, Long> minutes = usageLogs.findAll().stream().collect(Collectors.groupingBy(
                log -> log.getBookingRequest().getUser().getId(), Collectors.summingLong(this::usedMinutes)));
        return new UsageSnapshot(minutes);
    }
    private long usedMinutes(UsageLog log) {
        if (log.getCheckInTime() == null) return 0;
        return Math.max(0, Duration.between(log.getCheckInTime(), log.getCheckOutTime() == null ? java.time.Instant.now() : log.getCheckOutTime()).toMinutes());
    }
    private com.smartlab.core.domain.BookingRequest toCore(BookingRequest booking) {
        return new com.smartlab.core.domain.BookingRequest(booking.getId(), booking.getResourceItem().getId(), booking.getUser().getId(),
                booking.getUser().getDepartment() == null ? new UUID(0, 0) : booking.getUser().getDepartment().getId(),
                com.smartlab.core.domain.PriorityClass.valueOf(booking.getPriorityClass().name()), booking.getRequestedStart(),
                booking.getRequestedEnd(), true, booking.getPurpose());
    }
}
