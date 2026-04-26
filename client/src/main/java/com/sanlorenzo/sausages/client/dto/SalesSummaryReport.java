package com.sanlorenzo.sausages.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SalesSummaryReport(Instant from, Instant to, long saleCount, BigDecimal totalRevenue) {}
