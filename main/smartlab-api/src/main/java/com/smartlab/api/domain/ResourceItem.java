package com.smartlab.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.JoinTable;
import jakarta.persistence.Table;

import java.util.UUID;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "resources")
public class ResourceItem {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lab_id", nullable = false)
    private Lab lab;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "resource_type", nullable = false)
    private ResourceType type;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false, columnDefinition = "text")
    private String prerequisites;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResourceStatus status;

    @ManyToMany
    @JoinTable(name = "resource_certifications", joinColumns = @JoinColumn(name = "resource_id"), inverseJoinColumns = @JoinColumn(name = "certification_id"))
    private Set<Certification> requiredCertifications = new HashSet<>();

    protected ResourceItem() { }

    public ResourceItem(UUID id, Lab lab, String name, ResourceType type, int capacity, String prerequisites,
                        ResourceStatus status) {
        this.id = id;
        this.lab = lab;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this.prerequisites = prerequisites;
        this.status = status;
    }

    public UUID getId() { return id; }
    public Lab getLab() { return lab; }
    public String getName() { return name; }
    public ResourceType getType() { return type; }
    public int getCapacity() { return capacity; }
    public String getPrerequisites() { return prerequisites; }
    public ResourceStatus getStatus() { return status; }
    public Set<Certification> getRequiredCertifications() { return Set.copyOf(requiredCertifications); }
    public void requireCertification(Certification certification) { requiredCertifications.add(certification); }

    public void update(Lab lab, String name, ResourceType type, int capacity, String prerequisites, ResourceStatus status) {
        this.lab = lab;
        this.name = name;
        this.type = type;
        this.capacity = capacity;
        this.prerequisites = prerequisites;
        this.status = status;
    }

    public void setStatus(ResourceStatus status) { this.status = status; }
}
