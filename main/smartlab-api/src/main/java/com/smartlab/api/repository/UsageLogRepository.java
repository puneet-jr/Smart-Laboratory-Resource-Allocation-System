package com.smartlab.api.repository;

import com.smartlab.api.domain.UsageLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface UsageLogRepository extends JpaRepository<UsageLog, UUID> {
    java.util.Optional<UsageLog> findByBookingRequestId(UUID bookingRequestId);
}
