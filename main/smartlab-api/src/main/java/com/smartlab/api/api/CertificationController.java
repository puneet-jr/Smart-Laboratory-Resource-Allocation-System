package com.smartlab.api.api;

import com.smartlab.api.domain.Certification;
import com.smartlab.api.domain.ResourceItem;
import com.smartlab.api.repository.ResourceItemRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/certifications")
public class CertificationController {
    private final CatalogSecurityService catalog;
    private final ResourceItemRepository resources;
    public CertificationController(CatalogSecurityService catalog, ResourceItemRepository resources) { this.catalog = catalog; this.resources = resources; }
    @PostMapping @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.CREATED)
    public CertificationResponse create(@Valid @RequestBody CertificationRequest request) { return CertificationResponse.from(catalog.create(request.code(), request.name())); }
    @PostMapping("/users/{userId}/{certificationId}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void grant(@PathVariable UUID userId, @PathVariable UUID certificationId) { catalog.grant(userId, certificationId); }
    @PostMapping("/resources/{resourceId}/{certificationId}") @PreAuthorize("hasRole('ADMIN')") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void require(@PathVariable UUID resourceId, @PathVariable UUID certificationId) {
        ResourceItem resource = resources.findById(resourceId).orElseThrow(() -> new IllegalArgumentException("Resource not found"));
        catalog.requireForResource(resource, certificationId);
    }
    public record CertificationRequest(@NotBlank String code, @NotBlank String name) { }
    public record CertificationResponse(UUID id, String code, String name) { static CertificationResponse from(Certification certification) { return new CertificationResponse(certification.getId(), certification.getCode(), certification.getName()); } }
}
