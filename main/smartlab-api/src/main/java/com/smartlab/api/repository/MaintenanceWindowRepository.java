package com.smartlab.api.repository;
import com.smartlab.api.domain.MaintenanceWindow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
public interface MaintenanceWindowRepository extends JpaRepository<MaintenanceWindow, UUID> {
    List<MaintenanceWindow> findByResourceItemIdAndStartsAtLessThanAndEndsAtGreaterThan(UUID resourceId, Instant end, Instant start);
}
