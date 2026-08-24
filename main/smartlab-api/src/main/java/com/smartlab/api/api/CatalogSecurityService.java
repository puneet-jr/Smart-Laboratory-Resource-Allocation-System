package com.smartlab.api.api;

import com.smartlab.api.domain.Certification;
import com.smartlab.api.domain.MaintenanceWindow;
import com.smartlab.api.domain.ResourceItem;
import com.smartlab.api.domain.ResourceStatus;
import com.smartlab.api.domain.User;
import com.smartlab.api.repository.CertificationRepository;
import com.smartlab.api.repository.MaintenanceWindowRepository;
import com.smartlab.api.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Catalog eligibility uses Criteria API for the database candidate query and exact relationship checks in one transaction. */
@Service
@Transactional
public class CatalogSecurityService {
    private final CertificationRepository certifications;
    private final UserRepository users;
    private final MaintenanceWindowRepository maintenanceWindows;
    private final EntityManager entityManager;
    public CatalogSecurityService(CertificationRepository certifications, UserRepository users, MaintenanceWindowRepository maintenanceWindows,
                                  EntityManager entityManager) {
        this.certifications = certifications; this.users = users; this.maintenanceWindows = maintenanceWindows; this.entityManager = entityManager;
    }
    public Certification create(String code, String name) {
        return certifications.save(new Certification(UUID.randomUUID(), code.trim().toUpperCase(), name.trim()));
    }
    public void grant(UUID userId, UUID certificationId) { requireUser(userId).grantCertification(requireCertification(certificationId)); }
    public void requireForResource(ResourceItem resource, UUID certificationId) { resource.requireCertification(requireCertification(certificationId)); }
    public MaintenanceWindow schedule(ResourceItem resource, Instant startsAt, Instant endsAt, String reason) {
        if (!endsAt.isAfter(startsAt)) throw new IllegalArgumentException("Maintenance end must be after start");
        return maintenanceWindows.save(new MaintenanceWindow(UUID.randomUUID(), resource, startsAt, endsAt, reason.trim()));
    }
    @Transactional(readOnly = true)
    public List<ResourceItem> compatible(String email, Instant startsAt, Instant endsAt) {
        if (!endsAt.isAfter(startsAt)) throw new IllegalArgumentException("End must be after start");
        User user = users.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("User not found"));
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<ResourceItem> query = builder.createQuery(ResourceItem.class);
        Root<ResourceItem> resource = query.from(ResourceItem.class);
        query.select(resource).where(builder.equal(resource.get("status"), ResourceStatus.AVAILABLE));
        return entityManager.createQuery(query).getResultList().stream()
                .filter(item -> item.getRequiredCertifications().stream().allMatch(cert -> user.hasCertification(cert.getId())))
                .filter(item -> maintenanceWindows.findByResourceItemIdAndStartsAtLessThanAndEndsAtGreaterThan(item.getId(), endsAt, startsAt).isEmpty())
                .toList();
    }
    private User requireUser(UUID id) { return users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found")); }
    private Certification requireCertification(UUID id) { return certifications.findById(id).orElseThrow(() -> new IllegalArgumentException("Certification not found")); }
}
