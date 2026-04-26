package com.sanlorenzo.sausages.server.api;

import com.sanlorenzo.sausages.server.api.dto.InventoryValuationReport;
import com.sanlorenzo.sausages.server.api.dto.ProductDto;
import com.sanlorenzo.sausages.server.api.dto.SalesSummaryReport;
import com.sanlorenzo.sausages.server.service.ReportService;
import java.time.Instant;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales-summary")
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER','SALES_CLERK','REPORT_VIEWER')")
    public SalesSummaryReport salesSummary(
            @RequestParam("from") Instant from, @RequestParam("to") Instant to) {
        return reportService.salesSummary(from, to);
    }

    @GetMapping("/inventory-valuation")
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER','REPORT_VIEWER')")
    public InventoryValuationReport inventoryValuation() {
        return reportService.inventoryValuation();
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER','REPORT_VIEWER')")
    public List<ProductDto> lowStock() {
        return reportService.lowStock();
    }
}
