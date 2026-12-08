package com.kodnest.repository;

import com.kodnest.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long> {

    boolean existsByOwnerIdAndNameIgnoreCase(Long ownerId, String name);
    List<Item> findByOwnerIdOrderByNameAsc(Long ownerId);
    Optional<Item> findByIdAndOwnerId(Long id, Long ownerId);
}
