package com.smartlab.api.repository;

import com.smartlab.api.domain.BookingDecisionAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BookingDecisionAuditRepository extends JpaRepository<BookingDecisionAudit, UUID> { }
