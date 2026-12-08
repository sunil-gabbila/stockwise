package com.kodnest.service;

import com.kodnest.dto.ItemRequest;
import com.kodnest.dto.ItemResponse;
import com.kodnest.dto.DashboardResponse;
import com.kodnest.dto.StockMovementResponse;
import java.util.List;

public interface ItemService {

    ItemResponse add(String email, ItemRequest request);

    List<ItemResponse> findAll(String email);

    ItemResponse updateQuantity(String email, Long id, int quantity);

    ItemResponse updateQuantity(String email, Long id, int quantity, String reason);

    DashboardResponse getDashboard(String email);

    List<StockMovementResponse> findMovements(String email, Long id);
}
