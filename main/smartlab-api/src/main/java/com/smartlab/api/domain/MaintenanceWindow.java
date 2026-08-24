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
@Table(name = "maintenance_windows")
public class MaintenanceWindow {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "resource_id", nullable = false) private ResourceItem resourceItem;
    @Column(name = "starts_at", nullable = false) private Instant startsAt;
    @Column(name = "ends_at", nullable = false) private Instant endsAt;
    @Column(nullable = false, length = 500) private String reason;
    protected MaintenanceWindow() { }
    public MaintenanceWindow(UUID id, ResourceItem resourceItem, Instant startsAt, Instant endsAt, String reason) {
        this.id = id; this.resourceItem = resourceItem; this.startsAt = startsAt; this.endsAt = endsAt; this.reason = reason;
    }
    public UUID getId() { return id; }
    public ResourceItem getResourceItem() { return resourceItem; }
    public Instant getStartsAt() { return startsAt; }
    public Instant getEndsAt() { return endsAt; }
    public String getReason() { return reason; }
}
