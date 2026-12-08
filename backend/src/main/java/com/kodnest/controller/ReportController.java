package com.kodnest.controller;

import com.kodnest.dto.SalesReportResponse;
import com.kodnest.service.ReportService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/sales")
    public SalesReportResponse sales(Principal principal) {
        return reportService.getSalesReport(principal.getName());
    }
}
