package com.smartlab.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "waitlist_entries")
public class WaitlistEntry {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "booking_request_id", nullable = false, unique = true)
    private BookingRequest bookingRequest;
    @Column(nullable = false) private int priority;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @Column(name = "offered_at") private Instant offeredAt;
    @Column(name = "offer_expires_at") private Instant offerExpiresAt;

    protected WaitlistEntry() { }
    public WaitlistEntry(UUID id, BookingRequest bookingRequest, int priority, Instant createdAt) {
        this.id = id; this.bookingRequest = bookingRequest; this.priority = priority; this.createdAt = createdAt;
    }
    public UUID getId() { return id; }
    public BookingRequest getBookingRequest() { return bookingRequest; }
    public int getPriority() { return priority; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getOfferExpiresAt() { return offerExpiresAt; }
    public boolean isOffered() { return offeredAt != null && offerExpiresAt != null; }
    public void offer(Instant now, Instant expiresAt) { offeredAt = now; offerExpiresAt = expiresAt; }
    public void clearOffer() { offeredAt = null; offerExpiresAt = null; }
}
