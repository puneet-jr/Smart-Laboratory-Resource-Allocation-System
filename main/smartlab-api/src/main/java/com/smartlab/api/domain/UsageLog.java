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
@Table(name = "usage_logs")
public class UsageLog {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_request_id", nullable = false)
    private BookingRequest bookingRequest;

    @Column(name = "check_in_time")
    private Instant checkInTime;

    @Column(name = "check_out_time")
    private Instant checkOutTime;

    protected UsageLog() { }

    public UsageLog(UUID id, BookingRequest bookingRequest, Instant checkInTime, Instant checkOutTime) {
        this.id = id;
        this.bookingRequest = bookingRequest;
        this.checkInTime = checkInTime;
        this.checkOutTime = checkOutTime;
    }

    public BookingRequest getBookingRequest() { return bookingRequest; }
    public Instant getCheckInTime() { return checkInTime; }
    public Instant getCheckOutTime() { return checkOutTime; }
    public void checkOut(Instant time) { this.checkOutTime = time; }
}
