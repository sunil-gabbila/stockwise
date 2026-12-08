package com.kodnest.service.impl;

import com.kodnest.dto.ItemRequest;
import com.kodnest.dto.ItemResponse;
import com.kodnest.dto.DashboardResponse;
import com.kodnest.dto.StockMovementResponse;
import com.kodnest.exception.ItemAlreadyExistsException;
import com.kodnest.model.Item;
import com.kodnest.model.StockMovement;
import com.kodnest.model.User;
import com.kodnest.repository.ItemRepository;
import com.kodnest.repository.StockMovementRepository;
import com.kodnest.repository.UserRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import com.kodnest.service.ItemService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class ItemServiceImpl implements ItemService {

    private final ItemRepository itemRepository;
    private final StockMovementRepository stockMovementRepository;
    private final UserRepository userRepository;

    public ItemServiceImpl(ItemRepository itemRepository, StockMovementRepository stockMovementRepository, UserRepository userRepository) {
        this.itemRepository = itemRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ItemResponse add(String email, ItemRequest request) {
        User owner = owner(email);
        String name = request.name().trim();
        if (itemRepository.existsByOwnerIdAndNameIgnoreCase(owner.getId(), name)) {
            throw new ItemAlreadyExistsException(
                    "A product named '" + name + "' already exists. Please choose a different name.");
        }

        Item savedItem = itemRepository.save(
                new Item(name, request.description(), request.quantity(), request.reorderLevel(), owner));
        return toResponse(savedItem);
    }

    @Override
    public List<ItemResponse> findAll(String email) {
        return itemRepository.findByOwnerIdOrderByNameAsc(owner(email).getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public ItemResponse updateQuantity(String email, Long id, int quantity) {
        return updateQuantity(email, id, quantity, null);
    }

    @Override
    public ItemResponse updateQuantity(String email, Long id, int quantity, String reason) {
        User owner = owner(email);
        Item item = itemRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
        int quantityChange = quantity - item.getQuantity();
        item.setQuantity(quantity);
        Item savedItem = itemRepository.save(item);
        if (quantityChange != 0) {
            String movementReason = reason == null || reason.isBlank() ? "Manual adjustment" : reason.trim();
            stockMovementRepository.save(new StockMovement(savedItem, quantityChange, movementReason));
        }
        return toResponse(savedItem);
    }

    @Override
    public DashboardResponse getDashboard(String email) {
        User owner = owner(email);
        List<ItemResponse> items = findAll(email);
        List<ItemResponse> lowStockItems = items.stream()
                .filter(item -> item.quantity() <= item.reorderLevel())
                .toList();
        Instant startOfToday = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
        return new DashboardResponse(
                items.size(),
                lowStockItems.size(),
                stockMovementRepository.countByItemOwnerIdAndCreatedAtGreaterThanEqual(owner.getId(), startOfToday),
                lowStockItems,
                stockMovementRepository.findTop10ByItemOwnerIdOrderByCreatedAtDesc(owner.getId()).stream().map(this::toMovementResponse).toList());
    }

    @Override
    public List<StockMovementResponse> findMovements(String email, Long id) {
        User owner = owner(email);
        if (itemRepository.findByIdAndOwnerId(id, owner.getId()).isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found.");
        return stockMovementRepository.findByItemIdAndItemOwnerIdOrderByCreatedAtDesc(id, owner.getId()).stream()
                .map(this::toMovementResponse)
                .toList();
    }

    private ItemResponse toResponse(Item item) {
        return new ItemResponse(item.getId(), item.getName(), item.getDescription(), item.getQuantity(), item.getReorderLevel());
    }

    private User owner(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required."));
    }

    private StockMovementResponse toMovementResponse(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(), movement.getItem().getId(), movement.getItem().getName(),
                movement.getQuantityChange(), movement.getReason(), movement.getCreatedAt());
    }
}
