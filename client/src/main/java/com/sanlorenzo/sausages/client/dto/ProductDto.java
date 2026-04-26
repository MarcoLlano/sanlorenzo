package com.sanlorenzo.sausages.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductDto(
        Long id,
        String name,
        String sku,
        BigDecimal unitPrice,
        int quantityOnHand,
        int reorderLevel,
        String description) {}
