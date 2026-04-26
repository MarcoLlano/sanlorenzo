package com.sanlorenzo.sausages.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SaleDto(
        Long id,
        Instant createdAt,
        String cashierUsername,
        String cashierFullName,
        BigDecimal totalAmount,
        String notes,
        List<SaleLineDto> lines) {}
