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
@Table(name = "booking_decision_audits")
public class BookingDecisionAudit {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_request_id", nullable = false)
    private BookingRequest bookingRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "decided_by", nullable = false)
    private User decidedBy;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private String outcome;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected BookingDecisionAudit() { }

    public BookingDecisionAudit(UUID id, BookingRequest bookingRequest, User decidedBy, String action,
                                String outcome, String reason, Instant occurredAt) {
        this.id = id;
        this.bookingRequest = bookingRequest;
        this.decidedBy = decidedBy;
        this.action = action;
        this.outcome = outcome;
        this.reason = reason;
        this.occurredAt = occurredAt;
    }
}
