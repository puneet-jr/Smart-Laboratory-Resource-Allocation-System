package com.smartlab.api.api.lifecycle;

import com.smartlab.api.api.BookingRequestController.BookingResponse;
import com.smartlab.api.domain.Notification;
import com.smartlab.api.repository.NotificationRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/waitlist")
public class WaitlistController {
    private final BookingLifecycleService lifecycle;
    private final NotificationRepository notifications;
    public WaitlistController(BookingLifecycleService lifecycle, NotificationRepository notifications) {
        this.lifecycle = lifecycle; this.notifications = notifications;
    }
    @PostMapping("/{bookingId}/accept")
    public BookingResponse accept(Authentication authentication, @PathVariable UUID bookingId) {
        return BookingResponse.from(lifecycle.acceptOffer(bookingId, authentication.getName()));
    }
    @GetMapping("/notifications")
    public List<NotificationResponse> notifications(Authentication authentication) {
        return notifications.findByUserEmailOrderByCreatedAtDesc(authentication.getName()).stream().map(NotificationResponse::from).toList();
    }
    public record NotificationResponse(UUID id, String message, Instant createdAt, Instant readAt) {
        static NotificationResponse from(Notification notification) { return new NotificationResponse(notification.getId(), notification.getMessage(), notification.getCreatedAt(), notification.getReadAt()); }
    }
}
