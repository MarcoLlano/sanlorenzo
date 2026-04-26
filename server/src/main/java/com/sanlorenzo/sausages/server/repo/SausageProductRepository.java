package com.sanlorenzo.sausages.server.repo;

import com.sanlorenzo.sausages.server.domain.SausageProduct;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SausageProductRepository extends JpaRepository<SausageProduct, Long> {

    boolean existsBySkuIgnoreCase(String sku);

    @Query("select p from SausageProduct p where p.quantityOnHand <= p.reorderLevel order by p.name")
    List<SausageProduct> findLowStock();
}
