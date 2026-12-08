package com.kodnest.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class SaleServiceImplTest {

    @Mock private ItemRepository itemRepository;
    @Mock private SaleRepository saleRepository;
    @Mock private StockMovementRepository stockMovementRepository;
    @Mock private UserRepository userRepository;

    private SaleServiceImpl saleService;

    @BeforeEach
    void setUp() {
        saleService = new SaleServiceImpl(itemRepository, saleRepository, stockMovementRepository, userRepository);
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(new User("owner@example.com", "hash")));
    }

    @Test
    void recordsSaleAndReducesStock() {
        Item item = new Item("Coffee", "Ground coffee", 8, 2);
        when(itemRepository.findByIdAndOwnerId(1L, null)).thenReturn(Optional.of(item));
        when(itemRepository.save(item)).thenReturn(item);
        when(saleRepository.save(any(Sale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SaleResponse response = saleService.record("owner@example.com", new SaleRequest(1L, 3, "Counter sale"));

        ArgumentCaptor<StockMovement> movement = ArgumentCaptor.forClass(StockMovement.class);
        verify(stockMovementRepository).save(movement.capture());
        assertEquals(5, item.getQuantity());
        assertEquals("Coffee", response.itemName());
        assertEquals(3, response.quantity());
        assertEquals(-3, movement.getValue().getQuantityChange());
        assertEquals("Sale: Counter sale", movement.getValue().getReason());
    }

    @Test
    void rejectsSaleThatExceedsAvailableStock() {
        Item item = new Item("Coffee", "Ground coffee", 2, 1);
        when(itemRepository.findByIdAndOwnerId(1L, null)).thenReturn(Optional.of(item));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> saleService.record("owner@example.com", new SaleRequest(1L, 3, null)));

        assertEquals(400, exception.getStatusCode().value());
        assertEquals(2, item.getQuantity());
    }
}
