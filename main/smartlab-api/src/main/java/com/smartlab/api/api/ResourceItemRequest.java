package com.smartlab.api.api;

import com.smartlab.api.domain.ResourceStatus;
import com.smartlab.api.domain.ResourceType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record ResourceItemRequest(@NotNull UUID labId, @NotBlank String name, @NotNull ResourceType type,
                                  @Min(1) int capacity, @NotBlank String prerequisites, @NotNull ResourceStatus status) { }
