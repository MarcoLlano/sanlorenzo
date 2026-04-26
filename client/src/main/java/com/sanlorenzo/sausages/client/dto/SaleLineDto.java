package com.sanlorenzo.sausages.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SaleLineDto(
        Long productId, String productName, String sku, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}
