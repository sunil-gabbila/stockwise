package com.kodnest.controller;

import com.kodnest.dto.SaleRequest;
import com.kodnest.dto.SaleResponse;
import com.kodnest.service.SaleService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping
    public List<SaleResponse> recent(Principal principal) {
        return saleService.findRecent(principal.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse record(Principal principal, @Valid @RequestBody SaleRequest request) {
        return saleService.record(principal.getName(), request);
    }
}
