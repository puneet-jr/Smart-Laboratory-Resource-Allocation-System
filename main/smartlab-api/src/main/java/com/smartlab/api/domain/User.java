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
@Table(name = "users")
public class User {
    @Id
    private UUID id;

    @Column(name = "display_name", nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToMany
    @JoinTable(name = "user_certifications", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "certification_id"))
    private Set<Certification> certifications = new HashSet<>();

    @Column(nullable = false)
    private boolean enabled = true;

    protected User() { }

    public User(UUID id, String name, String email, String passwordHash, Role role, Department department) {
        this.id = id;
        this.name = name;
        this.email = email.toLowerCase();
        this.username = this.email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.department = department;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public Department getDepartment() { return department; }
    public boolean isEnabled() { return enabled; }
    public Set<Certification> getCertifications() { return Set.copyOf(certifications); }
    public void grantCertification(Certification certification) { certifications.add(certification); }
    public boolean hasCertification(UUID certificationId) { return certifications.stream().anyMatch(certification -> certification.getId().equals(certificationId)); }
}
