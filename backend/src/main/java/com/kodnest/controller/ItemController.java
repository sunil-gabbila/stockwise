package com.kodnest.controller;

import com.kodnest.dto.ItemRequest;
import com.kodnest.dto.ItemResponse;
import com.kodnest.dto.QuantityRequest;
import com.kodnest.dto.StockMovementResponse;
import com.kodnest.service.ItemService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public List<ItemResponse> list(Principal principal) {
        return itemService.findAll(principal.getName());
    }

    @PostMapping
    public ResponseEntity<ItemResponse> add(Principal principal, @Valid @RequestBody ItemRequest request) {
        ItemResponse addedItem = itemService.add(principal.getName(), request);
        return ResponseEntity.created(URI.create("/api/items/" + addedItem.id())).body(addedItem);
    }

    @PutMapping("/{id}/quantity")
    public ItemResponse updateQuantity(Principal principal, @PathVariable Long id, @Valid @RequestBody QuantityRequest request) {
        return itemService.updateQuantity(principal.getName(), id, request.quantity(), request.reason());
    }

    @GetMapping("/{id}/movements")
    public List<StockMovementResponse> movements(Principal principal, @PathVariable Long id) {
        return itemService.findMovements(principal.getName(), id);
    }
}
