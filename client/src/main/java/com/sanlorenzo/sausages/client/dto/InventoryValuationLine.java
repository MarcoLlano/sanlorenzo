package com.sanlorenzo.sausages.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InventoryValuationLine(
        Long productId, String name, String sku, int quantityOnHand, BigDecimal unitPrice, BigDecimal lineValue) {}
