package com.smartlab.api.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record LabRequest(@NotBlank String name, @NotNull UUID departmentId, @NotBlank String location) { }
