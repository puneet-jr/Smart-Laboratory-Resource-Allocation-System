package com.smartlab.api.api;

import com.smartlab.api.domain.ResourceItem;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.time.Instant;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/resources")
public class ResourceItemController {
    private final FoundationService foundationService;
    private final CatalogSecurityService catalog;

    public ResourceItemController(FoundationService foundationService, CatalogSecurityService catalog) { this.foundationService = foundationService; this.catalog = catalog; }

    @GetMapping
    public List<ResourceResponse> list() { return foundationService.resources().stream().map(ResourceResponse::from).toList(); }

    @GetMapping("/{id}")
    public ResourceResponse get(@PathVariable UUID id) { return ResourceResponse.from(foundationService.readResource(id)); }

    @GetMapping("/compatible")
    public List<ResourceResponse> compatible(Authentication authentication, @org.springframework.web.bind.annotation.RequestParam Instant startsAt,
                                             @org.springframework.web.bind.annotation.RequestParam Instant endsAt) {
        return catalog.compatible(authentication.getName(), startsAt, endsAt).stream().map(ResourceResponse::from).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ResourceResponse create(@Valid @RequestBody ResourceItemRequest request) {
        return ResourceResponse.from(foundationService.createResource(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResourceResponse update(@PathVariable UUID id, @Valid @RequestBody ResourceItemRequest request) {
        return ResourceResponse.from(foundationService.updateResource(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) { foundationService.deleteResource(id); }

    public record ResourceResponse(UUID id, UUID labId, String name, String type, int capacity, String prerequisites, String status) {
        static ResourceResponse from(ResourceItem resource) {
            return new ResourceResponse(resource.getId(), resource.getLab().getId(), resource.getName(), resource.getType().name(),
                    resource.getCapacity(), resource.getPrerequisites(), resource.getStatus().name());
        }
    }
}
