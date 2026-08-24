package com.smartlab.api.api.lifecycle;

import com.smartlab.api.api.BookingRequestController.BookingResponse;
import com.smartlab.api.domain.BookingRequest;
import com.smartlab.api.domain.BookingRequestStatus;
import com.smartlab.api.domain.ResourceItem;
import com.smartlab.api.domain.ResourceStatus;
import com.smartlab.api.domain.MaintenanceLog;
import com.smartlab.api.repository.BookingRequestRepository;
import com.smartlab.api.repository.MaintenanceLogRepository;
import com.smartlab.api.repository.ResourceItemRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/technician")
@PreAuthorize("hasAnyRole('TECHNICIAN', 'ADMIN')")
public class TechnicianController {
    private final BookingLifecycleService lifecycle;
    private final ResourceItemRepository resources;
    private final BookingRequestRepository bookings;
    private final MaintenanceLogRepository maintenance;
    public TechnicianController(BookingLifecycleService lifecycle, ResourceItemRepository resources, BookingRequestRepository bookings,
                                MaintenanceLogRepository maintenance) {
        this.lifecycle = lifecycle; this.resources = resources; this.bookings = bookings; this.maintenance = maintenance;
    }
    @GetMapping("/occupancy")
    public List<OccupancyResponse> occupancy() {
        Instant now = Instant.now();
        List<BookingRequest> active = java.util.stream.Stream.concat(bookings.findByStatus(BookingRequestStatus.CONFIRMED).stream(),
                bookings.findByStatus(BookingRequestStatus.CHECKED_IN).stream()).toList();
        return resources.findAll().stream().map(resource -> OccupancyResponse.from(resource, active.stream()
                .filter(booking -> booking.getResourceItem().getId().equals(resource.getId()) && !booking.getRequestedEnd().isBefore(now))
                .min(Comparator.comparing(BookingRequest::getRequestedStart)).orElse(null))).toList();
    }
    @PostMapping("/bookings/{id}/check-in") public BookingResponse checkIn(Authentication auth, @PathVariable UUID id) { return BookingResponse.from(lifecycle.checkIn(id, auth.getName())); }
    @PostMapping("/bookings/{id}/check-out") public BookingResponse checkOut(Authentication auth, @PathVariable UUID id) { return BookingResponse.from(lifecycle.checkOut(id, auth.getName())); }
    @PostMapping("/resources/{id}/maintenance")
    public OccupancyResponse beginMaintenance(@PathVariable UUID id, @org.springframework.web.bind.annotation.RequestBody MaintenanceRequest request) {
        if (request.description() == null || request.description().isBlank()) throw new IllegalArgumentException("Maintenance description is required");
        ResourceItem resource = resources.findById(id).orElseThrow(() -> new IllegalArgumentException("Resource not found"));
        Instant start = request.startsAt() == null ? Instant.now() : request.startsAt();
        Instant end = request.endsAt() == null ? start.plusSeconds(3600) : request.endsAt();
        if (!end.isAfter(start)) throw new IllegalArgumentException("Maintenance end must be after start");
        maintenance.save(new MaintenanceLog(UUID.randomUUID(), resource, request.description().trim(), start, end));
        resource.setStatus(ResourceStatus.MAINTENANCE);
        return OccupancyResponse.from(resource, null);
    }
    @PostMapping("/resources/{id}/return-to-service")
    public OccupancyResponse returnToService(@PathVariable UUID id) {
        ResourceItem resource = resources.findById(id).orElseThrow(() -> new IllegalArgumentException("Resource not found"));
        resource.setStatus(ResourceStatus.AVAILABLE);
        return OccupancyResponse.from(resource, null);
    }
    public record OccupancyResponse(UUID resourceId, String resourceName, String resourceStatus, String bookingStatus, Instant nextBookingStart) {
        static OccupancyResponse from(ResourceItem resource, BookingRequest booking) { return new OccupancyResponse(resource.getId(), resource.getName(), resource.getStatus().name(), booking == null ? "FREE" : booking.getStatus().name(), booking == null ? null : booking.getRequestedStart()); }
    }
    public record MaintenanceRequest(String description, Instant startsAt, Instant endsAt) { }
}
