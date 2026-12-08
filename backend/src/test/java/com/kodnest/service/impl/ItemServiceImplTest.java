package com.kodnest.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kodnest.dto.ItemRequest;
import com.kodnest.dto.ItemResponse;
import com.kodnest.exception.ItemAlreadyExistsException;
import com.kodnest.model.Item;
import com.kodnest.model.StockMovement;
import com.kodnest.model.User;
import com.kodnest.repository.ItemRepository;
import com.kodnest.repository.StockMovementRepository;
import com.kodnest.repository.UserRepository;
import java.util.Optional;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ItemServiceImplTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;
    @Mock
    private UserRepository userRepository;

    private ItemServiceImpl itemService;
    private User owner;

    @BeforeEach
    void setUp() {
        itemService = new ItemServiceImpl(itemRepository, stockMovementRepository, userRepository);
        owner = new User("owner@example.com", "hash");
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(owner));
    }

    @Test
    void addThrowsMeaningfulErrorWhenNameAlreadyExists() {
        when(itemRepository.existsByOwnerIdAndNameIgnoreCase(null, "Coffee")).thenReturn(true);

        ItemAlreadyExistsException exception = assertThrows(
                ItemAlreadyExistsException.class,
                () -> itemService.add("owner@example.com", new ItemRequest(" Coffee ", "Ground coffee"))
        );

        assertEquals(
                "A product named 'Coffee' already exists. Please choose a different name.",
                exception.getMessage()
        );
        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    void addTrimsNameBeforeCheckingAndSaving() {
        when(itemRepository.existsByOwnerIdAndNameIgnoreCase(null, "Coffee")).thenReturn(false);
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ItemResponse response = itemService.add("owner@example.com", new ItemRequest(" Coffee ", "Ground coffee"));

        assertEquals("Coffee", response.name());
        assertEquals("Ground coffee", response.description());
        verify(itemRepository).existsByOwnerIdAndNameIgnoreCase(null, "Coffee");
    }

    @Test
    void addIncludesReorderLevelInSavedProduct() {
        when(itemRepository.existsByOwnerIdAndNameIgnoreCase(null, "Tea")).thenReturn(false);
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ItemResponse response = itemService.add("owner@example.com", new ItemRequest("Tea", "Loose leaf", 8, 3));

        assertEquals(8, response.quantity());
        assertEquals(3, response.reorderLevel());
    }

    @Test
    void stockAdjustmentRecordsMovementWithReason() {
        Item item = new Item("Coffee", "Ground coffee", 5, 2);
        when(itemRepository.findByIdAndOwnerId(1L, null)).thenReturn(Optional.of(item));
        when(itemRepository.save(item)).thenReturn(item);

        ItemResponse response = itemService.updateQuantity("owner@example.com", 1L, 8, "New delivery");

        ArgumentCaptor<StockMovement> movement = ArgumentCaptor.forClass(StockMovement.class);
        verify(stockMovementRepository).save(movement.capture());
        assertEquals(8, response.quantity());
        assertEquals(3, movement.getValue().getQuantityChange());
        assertEquals("New delivery", movement.getValue().getReason());
    }
}
