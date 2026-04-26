package com.sanlorenzo.sausages.server.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record InventoryValuationReport(BigDecimal totalValue, List<InventoryValuationLine> lines) {}
