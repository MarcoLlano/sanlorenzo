package com.sanlorenzo.sausages.server.api.dto;

import java.math.BigDecimal;

public record ProductDto(
        Long id,
        String name,
        String sku,
        BigDecimal unitPrice,
        int quantityOnHand,
        int reorderLevel,
        String description) {}
