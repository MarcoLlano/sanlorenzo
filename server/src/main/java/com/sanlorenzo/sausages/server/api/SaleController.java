package com.sanlorenzo.sausages.server.api;

import com.sanlorenzo.sausages.server.api.dto.CreateSaleRequest;
import com.sanlorenzo.sausages.server.api.dto.SaleDto;
import com.sanlorenzo.sausages.server.service.SaleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SALES_CLERK')")
    public SaleDto create(@Valid @RequestBody CreateSaleRequest request) {
        return saleService.createSale(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER','SALES_CLERK','REPORT_VIEWER')")
    public List<SaleDto> list() {
        return saleService.listRecent();
    }
}
