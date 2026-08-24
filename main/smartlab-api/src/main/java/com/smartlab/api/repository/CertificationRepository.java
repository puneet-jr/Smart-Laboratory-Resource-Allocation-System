package com.smartlab.api.repository;
import com.smartlab.api.domain.Certification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface CertificationRepository extends JpaRepository<Certification, UUID> { }
