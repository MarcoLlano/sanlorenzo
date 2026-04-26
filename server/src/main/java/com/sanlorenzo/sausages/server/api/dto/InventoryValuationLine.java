package com.sanlorenzo.sausages.server.api.dto;

import java.math.BigDecimal;

public record InventoryValuationLine(
        Long productId, String name, String sku, int quantityOnHand, BigDecimal unitPrice, BigDecimal lineValue) {}
