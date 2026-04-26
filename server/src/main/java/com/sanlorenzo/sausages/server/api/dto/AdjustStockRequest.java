package com.sanlorenzo.sausages.server.api.dto;

import jakarta.validation.constraints.NotNull;

public record AdjustStockRequest(@NotNull Integer delta, String reason) {}
