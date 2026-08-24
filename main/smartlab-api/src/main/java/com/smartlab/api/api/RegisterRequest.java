package com.smartlab.api.api;

import com.smartlab.api.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RegisterRequest(@NotBlank String name, @NotBlank @Email String email,
                              @NotBlank @Size(min = 8, max = 72) String password,
                              @NotNull Role role, UUID departmentId) { }
