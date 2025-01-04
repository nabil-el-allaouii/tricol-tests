package com.tricol.inventory_management.service;

import com.tricol.inventory_management.model.Product;
import com.tricol.inventory_management.model.StockLot;
import com.tricol.inventory_management.repository.StockLotRepository;
import com.tricol.inventory_management.repository.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockValuationTest {

    @Mock
    private StockLotRepository stockLotRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @InjectMocks
    private StockService stockService;

    @Test
    void testCalculateStockValuation_WithMultipleLots() {
        // Given
        StockLot lot1 = StockLot.builder()
                .remainingQuantity(50)
                .unitPrice(BigDecimal.valueOf(10))
                .build();

        StockLot lot2 = StockLot.builder()
                .remainingQuantity(30)
                .unitPrice(BigDecimal.valueOf(15))
                .build();

        StockLot lot3 = StockLot.builder()
                .remainingQuantity(20)
                .unitPrice(BigDecimal.valueOf(20))
                .build();

        when(stockLotRepository.findAll()).thenReturn(Arrays.asList(lot1, lot2, lot3));

        // When
        BigDecimal valuation = stockService.calculateStockValuation();

        // Then: (50*10) + (30*15) + (20*20) = 500 + 450 + 400 = 1350
        assertEquals(BigDecimal.valueOf(1350), valuation);
    }

    @Test
    void testCalculateStockValuation_EmptyStock() {
        // Given
        when(stockLotRepository.findAll()).thenReturn(List.of());

        // When
        BigDecimal valuation = stockService.calculateStockValuation();

        // Then
        assertEquals(BigDecimal.ZERO, valuation);
    }

    @Test
    void testCalculateStockValuationByProduct_FIFOMethod() {
        // Given
        Product product = new Product();
        product.setId(1L);

        StockLot oldLot = StockLot.builder()
                .product(product)
                .remainingQuantity(40)
                .unitPrice(BigDecimal.valueOf(8))
                .entryDate(LocalDate.now().minusDays(10))
                .build();

        StockLot newLot = StockLot.builder()
                .product(product)
                .remainingQuantity(60)
                .unitPrice(BigDecimal.valueOf(12))
                .entryDate(LocalDate.now().minusDays(5))
                .build();

        when(stockLotRepository.findAvailableLotsByProductOrderByEntryDate(1L))
                .thenReturn(Arrays.asList(oldLot, newLot));

        // When
        BigDecimal valuation = stockService.calculateStockValuationByProduct(1L);

        // Then: (40*8) + (60*12) = 320 + 720 = 1040
        assertEquals(BigDecimal.valueOf(1040), valuation);
    }

    @Test
    void testCalculateStockValuationByProduct_DifferentPrices() {
        // Given
        StockLot lot1 = StockLot.builder()
                .remainingQuantity(100)
                .unitPrice(BigDecimal.valueOf(5.50))
                .build();

        StockLot lot2 = StockLot.builder()
                .remainingQuantity(75)
                .unitPrice(BigDecimal.valueOf(7.25))
                .build();

        when(stockLotRepository.findAvailableLotsByProductOrderByEntryDate(1L))
                .thenReturn(Arrays.asList(lot1, lot2));

        // When
        BigDecimal valuation = stockService.calculateStockValuationByProduct(1L);

        // Then: (100*5.50) + (75*7.25) = 550 + 543.75 = 1093.75
        assertEquals(new BigDecimal("1093.75"), valuation);
    }
}
