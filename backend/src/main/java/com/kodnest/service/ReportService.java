package com.kodnest.service;

import com.kodnest.dto.SalesReportResponse;

public interface ReportService {

    SalesReportResponse getSalesReport(String email);
}
