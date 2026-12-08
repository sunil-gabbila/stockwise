package com.kodnest.controller;

import com.kodnest.dto.DashboardResponse;
import com.kodnest.service.ItemService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final ItemService itemService;

    public DashboardController(ItemService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public DashboardResponse getDashboard(Principal principal) {
        return itemService.getDashboard(principal.getName());
    }
}
