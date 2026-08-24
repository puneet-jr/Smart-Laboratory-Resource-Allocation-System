package com.smartlab.api.repository;

import com.smartlab.api.domain.BookingRequest;
import com.smartlab.api.domain.BookingRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRequestRepository extends JpaRepository<BookingRequest, UUID> {
    List<BookingRequest> findByUserIdOrderByRequestedStartDesc(UUID userId);
    List<BookingRequest> findByStatus(BookingRequestStatus status);

    @Query("select request.resourceItem.id from BookingRequest request where request.id = :id")
    Optional<UUID> findResourceItemIdById(@Param("id") UUID id);

    @Query(value = """
            select * from booking_requests
            where resource_item_id = :resourceItemId and status in ('CONFIRMED', 'CHECKED_IN')
              and requested_start < :requestedEnd and requested_end > :requestedStart
            for update
            """, nativeQuery = true)
    List<BookingRequest> findConfirmedOverlapForUpdate(@Param("resourceItemId") UUID resourceItemId,
                                                        @Param("requestedStart") Instant requestedStart,
                                                        @Param("requestedEnd") Instant requestedEnd);
}
