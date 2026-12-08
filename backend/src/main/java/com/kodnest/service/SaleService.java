package com.kodnest.service;

import com.kodnest.dto.SaleRequest;
import com.kodnest.dto.SaleResponse;
import java.util.List;

public interface SaleService {

    SaleResponse record(String email, SaleRequest request);

    List<SaleResponse> findRecent(String email);
}
