package com.kodnest.service.impl;

import com.kodnest.dto.SaleRequest;
import com.kodnest.dto.SaleResponse;
import com.kodnest.model.Item;
import com.kodnest.model.Sale;
import com.kodnest.model.StockMovement;
import com.kodnest.model.User;
import com.kodnest.repository.ItemRepository;
import com.kodnest.repository.SaleRepository;
import com.kodnest.repository.StockMovementRepository;
import com.kodnest.repository.UserRepository;
import com.kodnest.service.SaleService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class SaleServiceImpl implements SaleService {

    private final ItemRepository itemRepository;
    private final SaleRepository saleRepository;
    private final StockMovementRepository stockMovementRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public SaleResponse record(String email, SaleRequest request) {
        User owner = owner(email);
        Item item = itemRepository.findByIdAndOwnerId(request.itemId(), owner.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found."));
        if (request.quantity() > item.getQuantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only " + item.getQuantity() + " " + item.getName() + " available in stock.");
        }

        item.setQuantity(item.getQuantity() - request.quantity());
        Item updatedItem = itemRepository.save(item);
        String note = request.note() == null || request.note().isBlank() ? "Sale recorded" : request.note().trim();
        Sale savedSale = saleRepository.save(new Sale(updatedItem, request.quantity(), note));
        stockMovementRepository.save(new StockMovement(updatedItem, -request.quantity(), "Sale: " + note));
        return toResponse(savedSale);
    }

    @Override
    public List<SaleResponse> findRecent(String email) {
        return saleRepository.findTop20ByItemOwnerIdOrderByCreatedAtDesc(owner(email).getId())
                .stream().map(this::toResponse).toList();
    }

    private User owner(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required."));
    }

    private SaleResponse toResponse(Sale sale) {
        return new SaleResponse(sale.getId(), sale.getItem().getId(), sale.getItem().getName(),
                sale.getQuantity(), sale.getNote(), sale.getCreatedAt());
    }
}
