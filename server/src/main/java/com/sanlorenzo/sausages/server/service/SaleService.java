package com.sanlorenzo.sausages.server.service;

import com.sanlorenzo.sausages.server.api.dto.CreateSaleRequest;
import com.sanlorenzo.sausages.server.api.dto.SaleDto;
import com.sanlorenzo.sausages.server.api.dto.SaleLineDto;
import com.sanlorenzo.sausages.server.domain.AppUser;
import com.sanlorenzo.sausages.server.domain.Sale;
import com.sanlorenzo.sausages.server.domain.SaleLine;
import com.sanlorenzo.sausages.server.domain.SausageProduct;
import com.sanlorenzo.sausages.server.repo.AppUserRepository;
import com.sanlorenzo.sausages.server.repo.SaleRepository;
import com.sanlorenzo.sausages.server.repo.SausageProductRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SaleService {

    private final SaleRepository sales;
    private final SausageProductRepository products;
    private final AppUserRepository users;

    public SaleService(SaleRepository sales, SausageProductRepository products, AppUserRepository users) {
        this.sales = sales;
        this.products = products;
        this.users = users;
    }

    @Transactional
    public SaleDto createSale(CreateSaleRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser cashier = users
                .findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Unknown user"));

        List<SausageProduct> locked = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        Sale sale = new Sale();
        sale.setCreatedAt(Instant.now());
        sale.setCashier(cashier);
        sale.setNotes(request.notes());

        for (var lineReq : request.lines()) {
            SausageProduct product = products
                    .findById(lineReq.productId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown product id"));
            if (lineReq.quantity() > product.getQuantityOnHand()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock for " + product.getName() + " (available: " + product.getQuantityOnHand() + ")");
            }
            BigDecimal unit = product.getUnitPrice();
            BigDecimal lineTotal =
                    unit.multiply(BigDecimal.valueOf(lineReq.quantity())).setScale(2, RoundingMode.HALF_UP);
            SaleLine line = new SaleLine();
            line.setProduct(product);
            line.setQuantity(lineReq.quantity());
            line.setUnitPrice(unit);
            line.setLineTotal(lineTotal);
            sale.addLine(line);
            total = total.add(lineTotal);
            locked.add(product);
        }
        sale.setTotalAmount(total.setScale(2, RoundingMode.HALF_UP));

        for (int i = 0; i < request.lines().size(); i++) {
            var lineReq = request.lines().get(i);
            SausageProduct product = locked.get(i);
            product.setQuantityOnHand(product.getQuantityOnHand() - lineReq.quantity());
        }

        Sale saved = sales.save(sale);
        products.saveAll(locked);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<SaleDto> listRecent() {
        return sales.findAllForListing().stream().map(SaleService::toDto).toList();
    }

    private static SaleDto toDto(Sale s) {
        List<SaleLineDto> lines = s.getLines().stream()
                .map(l -> new SaleLineDto(
                        l.getProduct().getId(),
                        l.getProduct().getName(),
                        l.getProduct().getSku(),
                        l.getQuantity(),
                        l.getUnitPrice(),
                        l.getLineTotal()))
                .toList();
        return new SaleDto(
                s.getId(),
                s.getCreatedAt(),
                s.getCashier().getUsername(),
                s.getCashier().getFullName(),
                s.getTotalAmount(),
                s.getNotes(),
                lines);
    }
}
