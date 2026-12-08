package com.kodnest.repository;

import com.kodnest.model.Sale;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @EntityGraph(attributePaths = "item")
    List<Sale> findTop20ByItemOwnerIdOrderByCreatedAtDesc(Long ownerId);

    @EntityGraph(attributePaths = "item")
    List<Sale> findByItemOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
