package com.kodnest.dto;

import java.util.List;

public record SalesReportResponse(
        long salesToday,
        long unitsSoldToday,
        long totalSales,
        long totalUnitsSold,
        List<ProductSalesResponse> topProducts
) {
}
