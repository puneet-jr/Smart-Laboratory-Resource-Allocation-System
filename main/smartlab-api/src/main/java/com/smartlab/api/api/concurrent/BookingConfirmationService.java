package com.smartlab.api.api.concurrent;

import com.smartlab.api.domain.BookingDecisionAudit;
import com.smartlab.api.domain.BookingRequest;
import com.smartlab.api.domain.Role;
import com.smartlab.api.domain.User;
import com.smartlab.api.repository.BookingDecisionAuditRepository;
import com.smartlab.api.repository.BookingRequestRepository;
import com.smartlab.api.repository.UserRepository;
import com.smartlab.api.repository.MaintenanceWindowRepository;
import com.smartlab.api.domain.ResourceStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.util.UUID;

@Service
public class BookingConfirmationService {
    private final BookingRequestRepository bookingRequests;
    private final BookingDecisionAuditRepository audits;
    private final UserRepository users;
    private final ResourceLockCoordinator lockCoordinator;
    private final TransactionTemplate transactions;
    private final MaintenanceWindowRepository maintenanceWindows;

    public BookingConfirmationService(BookingRequestRepository bookingRequests, BookingDecisionAuditRepository audits,
                                      UserRepository users, ResourceLockCoordinator lockCoordinator,
                                      TransactionTemplate transactions, MaintenanceWindowRepository maintenanceWindows) {
        this.bookingRequests = bookingRequests;
        this.audits = audits;
        this.users = users;
        this.lockCoordinator = lockCoordinator;
        this.transactions = transactions;
        this.maintenanceWindows = maintenanceWindows;
    }

    public BookingRequest confirm(UUID bookingRequestId, String actorEmail) {
        UUID resourceId = bookingRequests.findResourceItemIdById(bookingRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Booking request not found"));
        return lockCoordinator.withResourceLock(resourceId,
                () -> transactions.execute(status -> confirmLocked(bookingRequestId, actorEmail)));
    }

    private BookingRequest confirmLocked(UUID bookingRequestId, String actorEmail) {
        User actor = users.findByEmailIgnoreCase(actorEmail)
                .orElseThrow(() -> new IllegalArgumentException("Authenticated user not found"));
        if (actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Only administrators can confirm booking requests");
        }
        BookingRequest request = bookingRequests.findById(bookingRequestId)
                .orElseThrow(() -> new IllegalArgumentException("Booking request not found"));
        if (request.getResourceItem().getStatus() != ResourceStatus.AVAILABLE) {
            throw new BookingConflictException("Resource is not available for confirmation");
        }
        if (!request.getResourceItem().getRequiredCertifications().stream()
                .allMatch(certification -> request.getUser().hasCertification(certification.getId()))) {
            throw new BookingConflictException("Requester no longer meets this resource's certification requirements");
        }
        if (!maintenanceWindows.findByResourceItemIdAndStartsAtLessThanAndEndsAtGreaterThan(request.getResourceItem().getId(),
                request.getRequestedEnd(), request.getRequestedStart()).isEmpty()) {
            throw new BookingConflictException("A maintenance window occupies this resource interval");
        }
        if (!bookingRequests.findConfirmedOverlapForUpdate(request.getResourceItem().getId(), request.getRequestedStart(),
                request.getRequestedEnd()).isEmpty()) {
            throw new BookingConflictException("A confirmed booking already occupies this resource interval");
        }
        request.confirm();
        bookingRequests.saveAndFlush(request);
        audits.save(new BookingDecisionAudit(UUID.randomUUID(), request, actor, "CONFIRM", "CONFIRMED",
                "Manual confirmation through concurrency-safe pipeline", Instant.now()));
        return request;
    }
}
