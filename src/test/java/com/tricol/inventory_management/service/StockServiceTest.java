package com.tricol.inventory_management.service;

import com.tricol.inventory_management.enums.MovementType;
import com.tricol.inventory_management.model.*;
import com.tricol.inventory_management.repository.StockLotRepository;
import com.tricol.inventory_management.repository.StockMovementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceTest {

    @Mock
    private StockLotRepository stockLotRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @InjectMocks
    private StockService stockService;

    private Product product;
    private Supplier supplier;
    private SupplierOrder supplierOrder;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setReference("PROD001");
        product.setName("Test Product");
        product.setUnitPrice(BigDecimal.valueOf(100));

        supplier = Supplier.builder()
                .id(1L)
                .companyName("Test Supplier")
                .build();

        supplierOrder = SupplierOrder.builder()
                .id(1L)
                .supplier(supplier)
                .orderDate(LocalDate.now())
                .items(new ArrayList<>())
                .build();
    }

    @Test
    void testProcessStockEntry_CreatesStockLotAndMovement() {
        // Given
        SupplierOrderItem item = SupplierOrderItem.builder()
                .id(1L)
                .product(product)
                .quantity(100)
                .unitPrice(BigDecimal.valueOf(50))
                .supplierOrder(supplierOrder)
                .build();
        supplierOrder.getItems().add(item);

        when(stockLotRepository.existsByLotNumber(anyString())).thenReturn(false);
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(i -> i.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));

        // When
        stockService.processStockEntry(supplierOrder);

        // Then
        verify(stockLotRepository, times(1)).save(any(StockLot.class));
        verify(stockMovementRepository, times(1)).save(any(StockMovement.class));
    }

    @Test
    void testProcessStockEntry_GeneratesUniqueLotNumber() {
        // Given
        SupplierOrderItem item = SupplierOrderItem.builder()
                .product(product)
                .quantity(50)
                .unitPrice(BigDecimal.valueOf(25))
                .supplierOrder(supplierOrder)
                .build();
        supplierOrder.getItems().add(item);

        when(stockLotRepository.existsByLotNumber(anyString())).thenReturn(false);
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(invocation -> {
            StockLot lot = invocation.getArgument(0);
            assertNotNull(lot.getLotNumber());
            assertTrue(lot.getLotNumber().contains("LOT-"));
            assertTrue(lot.getLotNumber().contains(product.getReference()));
            return lot;
        });

        // When
        stockService.processStockEntry(supplierOrder);

        // Then
        verify(stockLotRepository).save(any(StockLot.class));
    }

    @Test
    void testProcessStockEntry_SetsCorrectInitialAndRemainingQuantity() {
        // Given
        int expectedQuantity = 75;
        SupplierOrderItem item = SupplierOrderItem.builder()
                .product(product)
                .quantity(expectedQuantity)
                .unitPrice(BigDecimal.valueOf(30))
                .supplierOrder(supplierOrder)
                .build();
        supplierOrder.getItems().add(item);

        when(stockLotRepository.existsByLotNumber(anyString())).thenReturn(false);
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(invocation -> {
            StockLot lot = invocation.getArgument(0);
            assertEquals(expectedQuantity, lot.getInitialQuantity());
            assertEquals(expectedQuantity, lot.getRemainingQuantity());
            return lot;
        });

        // When
        stockService.processStockEntry(supplierOrder);

        // Then
        verify(stockLotRepository).save(any(StockLot.class));
    }

    @Test
    void testProcessStockEntry_CreatesMovementWithCorrectType() {
        // Given
        SupplierOrderItem item = SupplierOrderItem.builder()
                .product(product)
                .quantity(100)
                .unitPrice(BigDecimal.valueOf(40))
                .supplierOrder(supplierOrder)
                .build();
        supplierOrder.getItems().add(item);

        when(stockLotRepository.existsByLotNumber(anyString())).thenReturn(false);
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(i -> i.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(invocation -> {
            StockMovement movement = invocation.getArgument(0);
            assertEquals(MovementType.ENTREE, movement.getMovementType());
            assertEquals(product, movement.getProduct());
            assertEquals(supplierOrder, movement.getSupplierOrder());
            return movement;
        });

        // When
        stockService.processStockEntry(supplierOrder);

        // Then
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void testProcessStockEntry_HandlesMultipleItems() {
        // Given
        Product product2 = new Product();
        product2.setId(2L);
        product2.setReference("PROD002");

        SupplierOrderItem item1 = SupplierOrderItem.builder()
                .product(product)
                .quantity(50)
                .unitPrice(BigDecimal.valueOf(20))
                .supplierOrder(supplierOrder)
                .build();

        SupplierOrderItem item2 = SupplierOrderItem.builder()
                .product(product2)
                .quantity(30)
                .unitPrice(BigDecimal.valueOf(15))
                .supplierOrder(supplierOrder)
                .build();

        supplierOrder.getItems().add(item1);
        supplierOrder.getItems().add(item2);

        when(stockLotRepository.existsByLotNumber(anyString())).thenReturn(false);
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(i -> i.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));

        // When
        stockService.processStockEntry(supplierOrder);

        // Then
        verify(stockLotRepository, times(2)).save(any(StockLot.class));
        verify(stockMovementRepository, times(2)).save(any(StockMovement.class));
    }

    @Test
    void testProcessStockEntry_LinksLotToSupplierOrder() {
        // Given
        SupplierOrderItem item = SupplierOrderItem.builder()
                .product(product)
                .quantity(100)
                .unitPrice(BigDecimal.valueOf(50))
                .supplierOrder(supplierOrder)
                .build();
        supplierOrder.getItems().add(item);

        when(stockLotRepository.existsByLotNumber(anyString())).thenReturn(false);
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(invocation -> {
            StockLot lot = invocation.getArgument(0);
            assertEquals(supplierOrder, lot.getSupplierOrder());
            assertEquals(product, lot.getProduct());
            return lot;
        });

        // When
        stockService.processStockEntry(supplierOrder);

        // Then
        verify(stockLotRepository).save(any(StockLot.class));
    }
}
