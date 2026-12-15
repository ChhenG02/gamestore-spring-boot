package com.gamestore.sales.repository;

import com.gamestore.sales.entity.Sale;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SaleRepository extends JpaRepository<Sale, UUID> {

    @EntityGraph(attributePaths = {"items", "items.product"})
    List<Sale> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"items", "items.product"})
    List<Sale> findAllByCashierIdOrderByCreatedAtDesc(UUID cashierId);

    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Sale> findBySaleNumber(String saleNumber);

    @Query(value = "SELECT nextval('sale_number_seq')", nativeQuery = true)
    Long nextSaleSequence();
}
