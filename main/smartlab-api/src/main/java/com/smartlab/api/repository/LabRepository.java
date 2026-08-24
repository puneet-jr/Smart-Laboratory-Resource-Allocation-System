package com.smartlab.api.repository;

import com.smartlab.api.domain.Lab;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LabRepository extends JpaRepository<Lab, UUID> { }
