package com.smartlab.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "laboratories")
public class Lab {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(nullable = false)
    private String location;

    protected Lab() { }

    public Lab(UUID id, String name, Department department, String location) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.location = location;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public Department getDepartment() { return department; }
    public String getLocation() { return location; }

    public void update(String name, Department department, String location) {
        this.name = name;
        this.department = department;
        this.location = location;
    }
}
