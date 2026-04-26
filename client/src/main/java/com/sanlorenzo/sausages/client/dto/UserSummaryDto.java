package com.sanlorenzo.sausages.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserSummaryDto(Long id, String username, UserRole role, String fullName, boolean enabled) {}
