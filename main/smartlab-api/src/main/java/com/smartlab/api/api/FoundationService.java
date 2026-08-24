package com.smartlab.api.api;

import com.smartlab.api.domain.BookingRequest;
import com.smartlab.api.domain.Department;
import com.smartlab.api.domain.Lab;
import com.smartlab.api.domain.ResourceItem;
import com.smartlab.api.domain.ResourceStatus;
import com.smartlab.api.domain.Role;
import com.smartlab.api.domain.User;
import com.smartlab.api.repository.BookingRequestRepository;
import com.smartlab.api.repository.DepartmentRepository;
import com.smartlab.api.repository.LabRepository;
import com.smartlab.api.repository.ResourceItemRepository;
import com.smartlab.api.repository.UserRepository;
import com.smartlab.api.repository.MaintenanceWindowRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class FoundationService {
    private final DepartmentRepository departments;
    private final LabRepository labs;
    private final ResourceItemRepository resources;
    private final UserRepository users;
    private final BookingRequestRepository bookingRequests;
    private final PasswordEncoder passwordEncoder;
    private final MaintenanceWindowRepository maintenanceWindows;

    public FoundationService(DepartmentRepository departments, LabRepository labs, ResourceItemRepository resources,
                             UserRepository users, BookingRequestRepository bookingRequests, PasswordEncoder passwordEncoder,
                             MaintenanceWindowRepository maintenanceWindows) {
        this.departments = departments;
        this.labs = labs;
        this.resources = resources;
        this.users = users;
        this.bookingRequests = bookingRequests;
        this.passwordEncoder = passwordEncoder;
        this.maintenanceWindows = maintenanceWindows;
    }

    public User register(RegisterRequest request) {
        if (request.role() != Role.STUDENT) {
            throw new AccessDeniedException("Public registration can only create student accounts");
        }
        if (users.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException("Email is already registered");
        }
        Department department = request.departmentId() == null ? null : requireDepartment(request.departmentId());
        return users.save(new User(UUID.randomUUID(), request.name().trim(), request.email().trim(),
                passwordEncoder.encode(request.password()), request.role(), department));
    }

    @Transactional(readOnly = true)
    public List<Lab> labs() { return labs.findAll(); }

    @Transactional(readOnly = true)
    public Lab readLab(UUID id) { return requireLab(id); }

    public Lab createLab(LabRequest request) {
        return labs.save(new Lab(UUID.randomUUID(), request.name().trim(), requireDepartment(request.departmentId()), request.location().trim()));
    }

    public Lab updateLab(UUID id, LabRequest request) {
        Lab lab = requireLab(id);
        lab.update(request.name().trim(), requireDepartment(request.departmentId()), request.location().trim());
        return lab;
    }

    public void deleteLab(UUID id) { labs.delete(requireLab(id)); }

    @Transactional(readOnly = true)
    public List<ResourceItem> resources() { return resources.findAll(); }

    @Transactional(readOnly = true)
    public ResourceItem readResource(UUID id) { return requireResource(id); }

    public ResourceItem createResource(ResourceItemRequest request) {
        return resources.save(new ResourceItem(UUID.randomUUID(), requireLab(request.labId()), request.name().trim(), request.type(),
                request.capacity(), request.prerequisites().trim(), request.status()));
    }

    public ResourceItem updateResource(UUID id, ResourceItemRequest request) {
        ResourceItem resource = requireResource(id);
        resource.update(requireLab(request.labId()), request.name().trim(), request.type(), request.capacity(),
                request.prerequisites().trim(), request.status());
        return resource;
    }

    public void deleteResource(UUID id) { resources.delete(requireResource(id)); }

    public BookingRequest createBooking(String email, BookingCreateRequest request) {
        User user = requireUser(email);
        ResourceItem resource = requireResource(request.resourceItemId());
        if (resource.getStatus() != ResourceStatus.AVAILABLE) {
            throw new IllegalArgumentException("Only available resources accept booking requests");
        }
        if (!resource.getRequiredCertifications().stream().allMatch(certification -> user.hasCertification(certification.getId()))) {
            throw new IllegalArgumentException("Requester does not hold every certification required by this resource");
        }
        if (!maintenanceWindows.findByResourceItemIdAndStartsAtLessThanAndEndsAtGreaterThan(resource.getId(),
                request.requestedEnd(), request.requestedStart()).isEmpty()) {
            throw new IllegalArgumentException("Resource has a maintenance window during the requested interval");
        }
        return bookingRequests.save(new BookingRequest(UUID.randomUUID(), user, resource, request.requestedStart(),
                request.requestedEnd(), request.priorityClass(), request.purpose().trim()));
    }

    @Transactional(readOnly = true)
    public BookingRequest readBooking(String email, UUID bookingId) {
        BookingRequest request = bookingRequests.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking request not found"));
        User actor = requireUser(email);
        if (actor.getRole() != Role.ADMIN && !request.getUser().getId().equals(actor.getId())) {
            throw new AccessDeniedException("You can only view your own booking requests");
        }
        return request;
    }

    private User requireUser(String email) { return users.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("User not found")); }
    private Department requireDepartment(UUID id) { return departments.findById(id).orElseThrow(() -> new IllegalArgumentException("Department not found")); }
    private Lab requireLab(UUID id) { return labs.findById(id).orElseThrow(() -> new IllegalArgumentException("Lab not found")); }
    private ResourceItem requireResource(UUID id) { return resources.findById(id).orElseThrow(() -> new IllegalArgumentException("Resource not found")); }
}
