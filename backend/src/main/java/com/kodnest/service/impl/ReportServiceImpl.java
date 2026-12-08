package com.kodnest.service.impl;

import com.kodnest.dto.ProductSalesResponse;
import com.kodnest.dto.SalesReportResponse;
import com.kodnest.model.Sale;
import com.kodnest.model.User;
import com.kodnest.repository.SaleRepository;
import com.kodnest.repository.UserRepository;
import com.kodnest.service.ReportService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final SaleRepository saleRepository;
    private final UserRepository userRepository;

    @Override
    public SalesReportResponse getSalesReport(String email) {
        User owner = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required."));
        List<Sale> sales = saleRepository.findByItemOwnerIdOrderByCreatedAtDesc(owner.getId());
        Instant startOfToday = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
        List<Sale> todaySales = sales.stream().filter(sale -> !sale.getCreatedAt().isBefore(startOfToday)).toList();

        Map<Long, List<Sale>> salesByItem = sales.stream().collect(Collectors.groupingBy(sale -> sale.getItem().getId()));
        List<ProductSalesResponse> topProducts = salesByItem.values().stream()
                .map(itemSales -> new ProductSalesResponse(
                        itemSales.get(0).getItem().getId(),
                        itemSales.get(0).getItem().getName(),
                        itemSales.stream().mapToLong(Sale::getQuantity).sum()))
                .sorted(Comparator.comparingLong(ProductSalesResponse::unitsSold).reversed()
                        .thenComparing(ProductSalesResponse::itemName))
                .limit(5)
                .toList();

        return new SalesReportResponse(
                todaySales.size(),
                todaySales.stream().mapToLong(Sale::getQuantity).sum(),
                sales.size(),
                sales.stream().mapToLong(Sale::getQuantity).sum(),
                topProducts);
    }
}
