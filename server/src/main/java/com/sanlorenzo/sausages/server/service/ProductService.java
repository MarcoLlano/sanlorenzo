package com.sanlorenzo.sausages.server.service;

import com.sanlorenzo.sausages.server.api.dto.AdjustStockRequest;
import com.sanlorenzo.sausages.server.api.dto.CreateProductRequest;
import com.sanlorenzo.sausages.server.api.dto.ProductDto;
import com.sanlorenzo.sausages.server.domain.SausageProduct;
import com.sanlorenzo.sausages.server.repo.SausageProductRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final SausageProductRepository products;

    public ProductService(SausageProductRepository products) {
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<ProductDto> listAll() {
        return products.findAll().stream().map(ProductService::toDto).sorted((a, b) -> a.name().compareToIgnoreCase(b.name())).toList();
    }

    @Transactional
    public ProductDto create(CreateProductRequest req) {
        if (products.existsBySkuIgnoreCase(req.sku())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SKU already exists");
        }
        SausageProduct p = new SausageProduct();
        p.setName(req.name().trim());
        p.setSku(req.sku().trim());
        p.setUnitPrice(req.unitPrice());
        p.setQuantityOnHand(req.quantityOnHand());
        p.setReorderLevel(req.reorderLevel());
        p.setDescription(req.description());
        return toDto(products.save(p));
    }

    @Transactional
    public ProductDto adjustStock(Long productId, AdjustStockRequest req) {
        SausageProduct p = products
                .findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        int next = p.getQuantityOnHand() + req.delta();
        if (next < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock cannot be negative");
        }
        p.setQuantityOnHand(next);
        return toDto(products.save(p));
    }

    public static ProductDto toDto(SausageProduct p) {
        return new ProductDto(
                p.getId(),
                p.getName(),
                p.getSku(),
                p.getUnitPrice(),
                p.getQuantityOnHand(),
                p.getReorderLevel(),
                p.getDescription());
    }
}
