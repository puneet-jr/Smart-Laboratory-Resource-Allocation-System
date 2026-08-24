package com.smartlab.api.repository;

import com.smartlab.api.domain.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WaitlistEntryRepository extends JpaRepository<WaitlistEntry, UUID> {
    Optional<WaitlistEntry> findByBookingRequestId(UUID bookingRequestId);
    List<WaitlistEntry> findByBookingRequestResourceItemIdOrderByPriorityDescCreatedAtAsc(UUID resourceId);
}
