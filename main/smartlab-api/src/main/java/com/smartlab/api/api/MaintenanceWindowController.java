package com.smartlab.api.api;

import com.smartlab.api.domain.MaintenanceWindow;
import com.smartlab.api.domain.ResourceItem;
import com.smartlab.api.repository.ResourceItemRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/resources/{resourceId}/maintenance-windows")
@PreAuthorize("hasRole('ADMIN')")
public class MaintenanceWindowController {
    private final CatalogSecurityService catalog;
    private final ResourceItemRepository resources;
    public MaintenanceWindowController(CatalogSecurityService catalog, ResourceItemRepository resources) { this.catalog = catalog; this.resources = resources; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public WindowResponse create(@PathVariable UUID resourceId, @Valid @RequestBody WindowRequest request) {
        ResourceItem resource = resources.findById(resourceId).orElseThrow(() -> new IllegalArgumentException("Resource not found"));
        return WindowResponse.from(catalog.schedule(resource, request.startsAt(), request.endsAt(), request.reason()));
    }
    public record WindowRequest(@NotNull @Future Instant startsAt, @NotNull @Future Instant endsAt, @NotBlank String reason) {
        public WindowRequest { if (startsAt != null && endsAt != null && !endsAt.isAfter(startsAt)) throw new IllegalArgumentException("Maintenance end must be after start"); }
    }
    public record WindowResponse(UUID id, UUID resourceId, Instant startsAt, Instant endsAt, String reason) {
        static WindowResponse from(MaintenanceWindow window) { return new WindowResponse(window.getId(), window.getResourceItem().getId(), window.getStartsAt(), window.getEndsAt(), window.getReason()); }
    }
}
