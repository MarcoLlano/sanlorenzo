package com.sanlorenzo.sausages.server.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateSaleLineRequest(@NotNull Long productId, @Min(1) int quantity) {}
