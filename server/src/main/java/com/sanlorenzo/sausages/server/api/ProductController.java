package com.sanlorenzo.sausages.server.api;

import com.sanlorenzo.sausages.server.api.dto.AdjustStockRequest;
import com.sanlorenzo.sausages.server.api.dto.CreateProductRequest;
import com.sanlorenzo.sausages.server.api.dto.ProductDto;
import com.sanlorenzo.sausages.server.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @PreAuthorize(
            "hasAnyRole('ADMIN','INVENTORY_MANAGER','SALES_CLERK','REPORT_VIEWER')")
    public List<ProductDto> list() {
        return productService.listAll();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
    public ProductDto create(@Valid @RequestBody CreateProductRequest request) {
        return productService.create(request);
    }

    @PostMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
    public ProductDto adjustStock(@PathVariable Long id, @Valid @RequestBody AdjustStockRequest request) {
        return productService.adjustStock(id, request);
    }
}
