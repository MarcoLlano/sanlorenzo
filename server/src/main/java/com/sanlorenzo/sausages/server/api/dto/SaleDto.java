package com.sanlorenzo.sausages.server.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SaleDto(
        Long id,
        Instant createdAt,
        String cashierUsername,
        String cashierFullName,
        BigDecimal totalAmount,
        String notes,
        List<SaleLineDto> lines) {}
