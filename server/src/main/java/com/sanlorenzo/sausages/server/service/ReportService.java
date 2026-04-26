package com.sanlorenzo.sausages.server.service;

import com.sanlorenzo.sausages.server.api.dto.InventoryValuationLine;
import com.sanlorenzo.sausages.server.api.dto.InventoryValuationReport;
import com.sanlorenzo.sausages.server.api.dto.ProductDto;
import com.sanlorenzo.sausages.server.api.dto.SalesSummaryReport;
import com.sanlorenzo.sausages.server.domain.SausageProduct;
import com.sanlorenzo.sausages.server.repo.SaleRepository;
import com.sanlorenzo.sausages.server.repo.SausageProductRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final SaleRepository sales;
    private final SausageProductRepository products;

    public ReportService(SaleRepository sales, SausageProductRepository products) {
        this.sales = sales;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public SalesSummaryReport salesSummary(Instant from, Instant to) {
        BigDecimal revenue = sales.sumTotalBetween(from, to);
        long count = sales.countBetween(from, to);
        return new SalesSummaryReport(from, to, count, revenue);
    }

    @Transactional(readOnly = true)
    public InventoryValuationReport inventoryValuation() {
        List<SausageProduct> all = products.findAll();
        BigDecimal total = BigDecimal.ZERO;
        List<InventoryValuationLine> lines = all.stream()
                .map(p -> {
                    BigDecimal line = p.getUnitPrice()
                            .multiply(BigDecimal.valueOf(p.getQuantityOnHand()))
                            .setScale(2, RoundingMode.HALF_UP);
                    return new InventoryValuationLine(
                            p.getId(), p.getName(), p.getSku(), p.getQuantityOnHand(), p.getUnitPrice(), line);
                })
                .sorted((a, b) -> a.name().compareToIgnoreCase(b.name()))
                .toList();
        for (InventoryValuationLine l : lines) {
            total = total.add(l.lineValue());
        }
        return new InventoryValuationReport(total.setScale(2, RoundingMode.HALF_UP), lines);
    }

    @Transactional(readOnly = true)
    public List<ProductDto> lowStock() {
        return products.findLowStock().stream().map(ProductService::toDto).toList();
    }
}
