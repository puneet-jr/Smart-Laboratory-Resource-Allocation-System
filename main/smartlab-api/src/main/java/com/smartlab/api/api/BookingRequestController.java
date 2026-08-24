package com.smartlab.api.api;

import com.smartlab.api.api.concurrent.BookingConfirmationService;
import com.smartlab.api.domain.BookingRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/booking-requests")
public class BookingRequestController {
    private final FoundationService foundationService;
    private final BookingConfirmationService confirmationService;

    public BookingRequestController(FoundationService foundationService, BookingConfirmationService confirmationService) {
        this.foundationService = foundationService;
        this.confirmationService = confirmationService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'FACULTY', 'TECHNICIAN', 'ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(Authentication authentication, @Valid @RequestBody BookingCreateRequest request) {
        return BookingResponse.from(foundationService.createBooking(authentication.getName(), request));
    }

    @GetMapping("/{id}")
    public BookingResponse get(Authentication authentication, @PathVariable UUID id) {
        return BookingResponse.from(foundationService.readBooking(authentication.getName(), id));
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public BookingResponse confirm(Authentication authentication, @PathVariable UUID id) {
        return BookingResponse.from(confirmationService.confirm(id, authentication.getName()));
    }

    public record BookingResponse(UUID id, UUID userId, UUID resourceItemId, Instant requestedStart, Instant requestedEnd,
                                  String priorityClass, String purpose, String status, long version) {
        public static BookingResponse from(BookingRequest request) {
            return new BookingResponse(request.getId(), request.getUser().getId(), request.getResourceItem().getId(),
                    request.getRequestedStart(), request.getRequestedEnd(), request.getPriorityClass().name(), request.getPurpose(),
                    request.getStatus().name(), request.getVersion());
        }
    }
}
