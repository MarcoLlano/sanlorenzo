package com.sanlorenzo.sausages.server.api.dto;

import com.sanlorenzo.sausages.server.domain.UserRole;

public record UserSummaryDto(Long id, String username, UserRole role, String fullName, boolean enabled) {}
