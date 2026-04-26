package com.sanlorenzo.sausages.server.api.dto;

import com.sanlorenzo.sausages.server.domain.UserRole;

public record LoginResponse(
        String token, String username, UserRole role, String fullName, long expiresInSeconds) {}
