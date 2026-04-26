package com.sanlorenzo.sausages.server.repo;

import com.sanlorenzo.sausages.server.domain.Sale;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Query("select coalesce(sum(s.totalAmount), 0) from Sale s where s.createdAt >= :from and s.createdAt < :to")
    BigDecimal sumTotalBetween(@Param("from") Instant from, @Param("to") Instant to);

    @Query("select count(s) from Sale s where s.createdAt >= :from and s.createdAt < :to")
    long countBetween(@Param("from") Instant from, @Param("to") Instant to);

    @EntityGraph(attributePaths = {"cashier", "lines", "lines.product"})
    @Query("select s from Sale s order by s.createdAt desc")
    List<Sale> findAllForListing();
}
