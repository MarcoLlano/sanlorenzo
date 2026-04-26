package com.sanlorenzo.sausages.server.api.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record SalesSummaryReport(Instant from, Instant to, long saleCount, BigDecimal totalRevenue) {}
