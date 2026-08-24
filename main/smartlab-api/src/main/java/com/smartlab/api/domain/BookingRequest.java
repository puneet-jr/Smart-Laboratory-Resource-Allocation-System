package com.smartlab.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "booking_requests")
public class BookingRequest {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resource_item_id", nullable = false)
    private ResourceItem resourceItem;

    @Column(name = "requested_start", nullable = false)
    private Instant requestedStart;

    @Column(name = "requested_end", nullable = false)
    private Instant requestedEnd;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority_class", nullable = false)
    private PriorityClass priorityClass;

    @Column(nullable = false, length = 500)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingRequestStatus status;

    @Version
    private long version;

    protected BookingRequest() { }

    public BookingRequest(UUID id, User user, ResourceItem resourceItem, Instant requestedStart, Instant requestedEnd,
                          PriorityClass priorityClass, String purpose) {
        this.id = id;
        this.user = user;
        this.resourceItem = resourceItem;
        this.requestedStart = requestedStart;
        this.requestedEnd = requestedEnd;
        this.priorityClass = priorityClass;
        this.purpose = purpose;
        this.status = BookingRequestStatus.PENDING;
    }

    public UUID getId() { return id; }
    public User getUser() { return user; }
    public ResourceItem getResourceItem() { return resourceItem; }
    public Instant getRequestedStart() { return requestedStart; }
    public Instant getRequestedEnd() { return requestedEnd; }
    public PriorityClass getPriorityClass() { return priorityClass; }
    public String getPurpose() { return purpose; }
    public BookingRequestStatus getStatus() { return status; }
    public long getVersion() { return version; }

    public void confirm() {
        if (status != BookingRequestStatus.PENDING) {
            throw new IllegalStateException("Only pending booking requests can be confirmed");
        }
        status = BookingRequestStatus.CONFIRMED;
    }

    public void waitlist() { status = BookingRequestStatus.WAITLISTED; }

    public void reoffer() {
        if (status != BookingRequestStatus.WAITLISTED) throw new IllegalStateException("Only waitlisted requests can be offered");
        status = BookingRequestStatus.PENDING;
    }

    public void checkIn() {
        if (status != BookingRequestStatus.CONFIRMED) throw new IllegalStateException("Only confirmed bookings can check in");
        status = BookingRequestStatus.CHECKED_IN;
    }

    public void complete() {
        if (status != BookingRequestStatus.CHECKED_IN) throw new IllegalStateException("Only checked-in bookings can check out");
        status = BookingRequestStatus.COMPLETED;
    }

    public void expire() {
        if (status != BookingRequestStatus.CONFIRMED) throw new IllegalStateException("Only unchecked confirmed bookings can expire");
        status = BookingRequestStatus.EXPIRED;
    }
}
