package com.smartlab.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "certifications")
public class Certification {
    @Id private UUID id;
    @Column(nullable = false, unique = true, length = 50) private String code;
    @Column(nullable = false, length = 160) private String name;
    protected Certification() { }
    public Certification(UUID id, String code, String name) { this.id = id; this.code = code; this.name = name; }
    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
}
