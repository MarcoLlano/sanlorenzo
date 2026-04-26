package com.sanlorenzo.sausages.server.api.dto;

import com.sanlorenzo.sausages.server.domain.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateUserRequest(
        @NotBlank String username,
        @NotBlank String password,
        @NotNull UserRole role,
        String fullName) {}
