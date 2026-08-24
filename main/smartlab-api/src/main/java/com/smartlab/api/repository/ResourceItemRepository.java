package com.smartlab.api.repository;

import com.smartlab.api.domain.ResourceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ResourceItemRepository extends JpaRepository<ResourceItem, UUID> { }
