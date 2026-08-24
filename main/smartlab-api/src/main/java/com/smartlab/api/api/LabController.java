package com.smartlab.api.api;

import com.smartlab.api.domain.Lab;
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

@RestController
@RequestMapping("/api/labs")
public class LabController {
    private final FoundationService foundationService;

    public LabController(FoundationService foundationService) { this.foundationService = foundationService; }

    @GetMapping
    public List<LabResponse> list() { return foundationService.labs().stream().map(LabResponse::from).toList(); }

    @GetMapping("/{id}")
    public LabResponse get(@PathVariable UUID id) { return LabResponse.from(foundationService.readLab(id)); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public LabResponse create(@Valid @RequestBody LabRequest request) { return LabResponse.from(foundationService.createLab(request)); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public LabResponse update(@PathVariable UUID id, @Valid @RequestBody LabRequest request) {
        return LabResponse.from(foundationService.updateLab(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) { foundationService.deleteLab(id); }

    public record LabResponse(UUID id, String name, UUID departmentId, String location) {
        static LabResponse from(Lab lab) { return new LabResponse(lab.getId(), lab.getName(), lab.getDepartment().getId(), lab.getLocation()); }
    }
}
