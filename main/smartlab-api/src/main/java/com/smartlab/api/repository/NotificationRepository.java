package com.smartlab.api.repository;
import com.smartlab.api.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findByUserEmailOrderByCreatedAtDesc(String email);
}
