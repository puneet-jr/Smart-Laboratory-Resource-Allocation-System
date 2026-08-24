package com.smartlab.api.api.lifecycle;

import com.smartlab.api.api.concurrent.BookingConfirmationService;
import com.smartlab.api.domain.BookingRequest;
import com.smartlab.api.domain.BookingRequestStatus;
import com.smartlab.api.domain.Notification;
import com.smartlab.api.domain.Role;
import com.smartlab.api.domain.UsageLog;
import com.smartlab.api.domain.User;
import com.smartlab.api.domain.WaitlistEntry;
import com.smartlab.api.repository.BookingRequestRepository;
import com.smartlab.api.repository.NotificationRepository;
import com.smartlab.api.repository.UsageLogRepository;
import com.smartlab.api.repository.UserRepository;
import com.smartlab.api.repository.WaitlistEntryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

/** Owns technician check-in/out and the grace-period to waitlist re-offer lifecycle. */
@Service
public class BookingLifecycleService {
    private final BookingRequestRepository bookings;
    private final UsageLogRepository usageLogs;
    private final WaitlistEntryRepository waitlist;
    private final NotificationRepository notifications;
    private final UserRepository users;
    private final BookingConfirmationService confirmations;
    private final int graceMinutes;
    private final int offerMinutes;

    public BookingLifecycleService(BookingRequestRepository bookings, UsageLogRepository usageLogs,
                                   WaitlistEntryRepository waitlist, NotificationRepository notifications,
                                   UserRepository users, BookingConfirmationService confirmations,
                                   @Value("${smartlab.lifecycle.grace-minutes:15}") int graceMinutes,
                                   @Value("${smartlab.lifecycle.offer-minutes:10}") int offerMinutes) {
        this.bookings = bookings; this.usageLogs = usageLogs; this.waitlist = waitlist; this.notifications = notifications;
        this.users = users; this.confirmations = confirmations; this.graceMinutes = graceMinutes; this.offerMinutes = offerMinutes;
    }

    @Transactional
    public BookingRequest checkIn(UUID bookingId, String actorEmail) {
        requireTechnician(actorEmail);
        BookingRequest booking = requireBooking(bookingId);
        booking.checkIn();
        usageLogs.save(new UsageLog(UUID.randomUUID(), booking, Instant.now(), null));
        return booking;
    }

    @Transactional
    public BookingRequest checkOut(UUID bookingId, String actorEmail) {
        requireTechnician(actorEmail);
        BookingRequest booking = requireBooking(bookingId);
        booking.complete();
        UsageLog usage = usageLogs.findByBookingRequestId(bookingId)
                .orElseThrow(() -> new IllegalStateException("Check-in log is missing"));
        usage.checkOut(Instant.now());
        return booking;
    }

    @Transactional
    public void addToWaitlist(BookingRequest booking, double score) {
        if (booking.getStatus() != BookingRequestStatus.PENDING) return;
        booking.waitlist();
        waitlist.findByBookingRequestId(booking.getId()).orElseGet(() ->
                waitlist.save(new WaitlistEntry(UUID.randomUUID(), booking, (int) Math.round(score * 100), Instant.now())));
    }

    @Transactional
    public BookingRequest acceptOffer(UUID bookingId, String actorEmail) {
        BookingRequest booking = requireBooking(bookingId);
        if (!booking.getUser().getEmail().equalsIgnoreCase(actorEmail)) throw new AccessDeniedException("Only the waitlisted requester can accept an offer");
        WaitlistEntry entry = waitlist.findByBookingRequestId(bookingId).orElseThrow(() -> new IllegalArgumentException("Waitlist entry not found"));
        if (!entry.isOffered() || entry.getOfferExpiresAt().isBefore(Instant.now())) throw new IllegalStateException("The waitlist offer is not active");
        booking.reoffer();
        entry.clearOffer();
        return confirmations.confirm(bookingId, systemAdminEmail());
    }

    @Scheduled(fixedDelayString = "${smartlab.lifecycle.reclamation-delay-ms:60000}")
    @Transactional
    public void reclaimExpiredBookings() {
        Instant deadline = Instant.now().minus(graceMinutes, ChronoUnit.MINUTES);
        for (BookingRequest booking : bookings.findByStatus(BookingRequestStatus.CONFIRMED)) {
            if (!booking.getRequestedStart().isAfter(deadline)) {
                booking.expire();
                notify(booking.getUser(), "Your booking expired because no check-in was recorded within the grace period.");
                offerNext(booking);
            }
        }
        for (WaitlistEntry entry : waitlist.findAll()) {
            if (entry.isOffered() && entry.getOfferExpiresAt().isBefore(Instant.now())) entry.clearOffer();
        }
    }

    private void offerNext(BookingRequest expired) {
        List<WaitlistEntry> candidates = waitlist.findByBookingRequestResourceItemIdOrderByPriorityDescCreatedAtAsc(expired.getResourceItem().getId());
        for (WaitlistEntry candidate : candidates) {
            BookingRequest booking = candidate.getBookingRequest();
            if (booking.getStatus() == BookingRequestStatus.WAITLISTED && overlaps(booking, expired)) {
                Instant now = Instant.now();
                candidate.offer(now, now.plus(offerMinutes, ChronoUnit.MINUTES));
                notify(booking.getUser(), "A resource is available. Accept the waitlist offer before " + candidate.getOfferExpiresAt() + ".");
                return;
            }
        }
    }

    private boolean overlaps(BookingRequest left, BookingRequest right) {
        return left.getRequestedStart().isBefore(right.getRequestedEnd()) && right.getRequestedStart().isBefore(left.getRequestedEnd());
    }
    private void notify(User user, String message) { notifications.save(new Notification(UUID.randomUUID(), user, message, Instant.now())); }
    private BookingRequest requireBooking(UUID id) { return bookings.findById(id).orElseThrow(() -> new IllegalArgumentException("Booking request not found")); }
    private void requireTechnician(String email) {
        Role role = users.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("User not found")).getRole();
        if (role != Role.TECHNICIAN && role != Role.ADMIN) throw new AccessDeniedException("Technician or administrator role is required");
    }
    private String systemAdminEmail() {
        return users.findAll().stream().filter(user -> user.getRole() == Role.ADMIN).findFirst()
                .orElseThrow(() -> new IllegalStateException("An administrator account is required for automated allocation")).getEmail();
    }
}
