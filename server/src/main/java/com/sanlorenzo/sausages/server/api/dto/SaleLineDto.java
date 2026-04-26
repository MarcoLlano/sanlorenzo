package com.sanlorenzo.sausages.server.api.dto;

import java.math.BigDecimal;

public record SaleLineDto(Long productId, String productName, String sku, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {}
