package com.kodnest.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.kodnest.dto.SalesReportResponse;
import com.kodnest.model.Item;
import com.kodnest.model.Sale;
import com.kodnest.model.User;
import com.kodnest.repository.SaleRepository;
import com.kodnest.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock private SaleRepository saleRepository;
    @Mock private UserRepository userRepository;

    private ReportServiceImpl reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportServiceImpl(saleRepository, userRepository);
        when(userRepository.findByEmail("owner@example.com")).thenReturn(Optional.of(new User("owner@example.com", "hash")));
    }

    @Test
    void summarizesSalesForTheSignedInOwner() {
        Item coffee = org.mockito.Mockito.mock(Item.class);
        when(coffee.getId()).thenReturn(1L);
        when(coffee.getName()).thenReturn("Coffee");
        when(saleRepository.findByItemOwnerIdOrderByCreatedAtDesc(null))
                .thenReturn(List.of(new Sale(coffee, 2, "Counter sale"), new Sale(coffee, 3, "Counter sale")));

        SalesReportResponse response = reportService.getSalesReport("owner@example.com");

        assertEquals(2, response.salesToday());
        assertEquals(5, response.unitsSoldToday());
        assertEquals(2, response.totalSales());
        assertEquals(5, response.totalUnitsSold());
        assertEquals(1, response.topProducts().size());
        assertEquals("Coffee", response.topProducts().get(0).itemName());
    }
}
