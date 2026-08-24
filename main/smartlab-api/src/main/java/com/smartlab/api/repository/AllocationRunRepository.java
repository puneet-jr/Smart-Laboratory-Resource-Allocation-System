package com.smartlab.api.repository;
import com.smartlab.api.domain.AllocationRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface AllocationRunRepository extends JpaRepository<AllocationRun, UUID> { }
