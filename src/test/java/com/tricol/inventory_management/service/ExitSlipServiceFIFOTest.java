package com.tricol.inventory_management.service;

import com.tricol.inventory_management.dto.request.create.ExitSlipCreateRequestDTO;
import com.tricol.inventory_management.dto.request.create.ExitSlipItemRequestDTO;
import com.tricol.inventory_management.enums.ExitReason;
import com.tricol.inventory_management.enums.ExitSlipStatus;
import com.tricol.inventory_management.enums.MovementType;
import com.tricol.inventory_management.mapper.ExitSlipMapper;
import com.tricol.inventory_management.model.*;
import com.tricol.inventory_management.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExitSlipServiceFIFOTest {

    @Mock
    private ExitSlipRepository exitSlipRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private StockLotRepository stockLotRepository;
    @Mock
    private StockMovementRepository stockMovementRepository;
    @Mock
    private ExitSlipMapper exitSlipMapper;

    @InjectMocks
    private ExitSlipService exitSlipService;

    private Product product;
    private ExitSlip exitSlip;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setReference("PROD001");
        product.setName("Test Product");
    }

    @Test
    void testFIFO_Scenario1_PartialConsumptionOfSingleLot() {
        // Given: One lot with 100 units, exit 30 units
        StockLot lot = StockLot.builder()
                .id(1L)
                .lotNumber("LOT-001")
                .product(product)
                .initialQuantity(100)
                .remainingQuantity(100)
                .unitPrice(BigDecimal.valueOf(10))
                .entryDate(LocalDate.now().minusDays(5))
                .build();

        exitSlip = ExitSlip.builder()
                .id(1L)
                .slipNumber("BS-001")
                .status(ExitSlipStatus.BROUILLON)
                .workshop("Atelier A")
                .items(new ArrayList<>())
                .build();

        ExitSlipItem item = ExitSlipItem.builder()
                .product(product)
                .quantity(30)
                .exitSlip(exitSlip)
                .build();
        exitSlip.getItems().add(item);

        when(exitSlipRepository.findById(1L)).thenReturn(Optional.of(exitSlip));
        when(stockLotRepository.findAvailableLotsByProductOrderByEntryDate(1L))
                .thenReturn(List.of(lot));
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(i -> i.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));
        when(exitSlipRepository.save(any(ExitSlip.class))).thenAnswer(i -> i.getArgument(0));

        // When
        exitSlipService.validateExitSlip(1L);

        // Then
        assertEquals(70, lot.getRemainingQuantity());
        verify(stockLotRepository).save(lot);
        verify(stockMovementRepository).save(argThat(movement ->
                movement.getMovementType() == MovementType.SORTIE &&
                movement.getQuantity() == 30 &&
                movement.getStockLot().equals(lot)
        ));
    }

    @Test
    void testFIFO_Scenario2_ConsumptionOfMultipleLots() {
        // Given: Two lots, exit requires both
        StockLot lot1 = StockLot.builder()
                .id(1L)
                .lotNumber("LOT-001")
                .product(product)
                .remainingQuantity(50)
                .unitPrice(BigDecimal.valueOf(10))
                .entryDate(LocalDate.now().minusDays(10))
                .build();

        StockLot lot2 = StockLot.builder()
                .id(2L)
                .lotNumber("LOT-002")
                .product(product)
                .remainingQuantity(80)
                .unitPrice(BigDecimal.valueOf(12))
                .entryDate(LocalDate.now().minusDays(5))
                .build();

        exitSlip = ExitSlip.builder()
                .id(1L)
                .slipNumber("BS-001")
                .status(ExitSlipStatus.BROUILLON)
                .workshop("Atelier A")
                .items(new ArrayList<>())
                .build();

        ExitSlipItem item = ExitSlipItem.builder()
                .product(product)
                .quantity(100) // Requires both lots
                .exitSlip(exitSlip)
                .build();
        exitSlip.getItems().add(item);

        when(exitSlipRepository.findById(1L)).thenReturn(Optional.of(exitSlip));
        when(stockLotRepository.findAvailableLotsByProductOrderByEntryDate(1L))
                .thenReturn(Arrays.asList(lot1, lot2));
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(i -> i.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));
        when(exitSlipRepository.save(any(ExitSlip.class))).thenAnswer(i -> i.getArgument(0));

        // When
        exitSlipService.validateExitSlip(1L);

        // Then
        assertEquals(0, lot1.getRemainingQuantity()); // Fully consumed
        assertEquals(30, lot2.getRemainingQuantity()); // Partially consumed
        verify(stockLotRepository, times(2)).save(any(StockLot.class));
        verify(stockMovementRepository, times(2)).save(any(StockMovement.class));
    }

    @Test
    void testFIFO_Scenario3_InsufficientStock_ThrowsException() {
        // Given: Only 50 units available, trying to exit 100
        StockLot lot = StockLot.builder()
                .id(1L)
                .lotNumber("LOT-001")
                .product(product)
                .remainingQuantity(50)
                .unitPrice(BigDecimal.valueOf(10))
                .entryDate(LocalDate.now())
                .build();

        exitSlip = ExitSlip.builder()
                .id(1L)
                .slipNumber("BS-001")
                .status(ExitSlipStatus.BROUILLON)
                .workshop("Atelier A")
                .items(new ArrayList<>())
                .build();

        ExitSlipItem item = ExitSlipItem.builder()
                .product(product)
                .quantity(100)
                .exitSlip(exitSlip)
                .build();
        exitSlip.getItems().add(item);

        when(exitSlipRepository.findById(1L)).thenReturn(Optional.of(exitSlip));
        when(stockLotRepository.findAvailableLotsByProductOrderByEntryDate(1L))
                .thenReturn(List.of(lot));

        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class, () ->
                exitSlipService.validateExitSlip(1L)
        );

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        verify(stockLotRepository, never()).save(any(StockLot.class));
        verify(stockMovementRepository, never()).save(any(StockMovement.class));
    }

    @Test
    void testFIFO_Scenario4_ExactStockConsumption() {
        // Given: Exactly 100 units available, exit 100
        StockLot lot = StockLot.builder()
                .id(1L)
                .lotNumber("LOT-001")
                .product(product)
                .remainingQuantity(100)
                .unitPrice(BigDecimal.valueOf(10))
                .entryDate(LocalDate.now())
                .build();

        exitSlip = ExitSlip.builder()
                .id(1L)
                .slipNumber("BS-001")
                .status(ExitSlipStatus.BROUILLON)
                .workshop("Atelier A")
                .items(new ArrayList<>())
                .build();

        ExitSlipItem item = ExitSlipItem.builder()
                .product(product)
                .quantity(100)
                .exitSlip(exitSlip)
                .build();
        exitSlip.getItems().add(item);

        when(exitSlipRepository.findById(1L)).thenReturn(Optional.of(exitSlip));
        when(stockLotRepository.findAvailableLotsByProductOrderByEntryDate(1L))
                .thenReturn(List.of(lot));
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(i -> i.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));
        when(exitSlipRepository.save(any(ExitSlip.class))).thenAnswer(i -> i.getArgument(0));

        // When
        exitSlipService.validateExitSlip(1L);

        // Then
        assertEquals(0, lot.getRemainingQuantity());
        verify(stockLotRepository).save(lot);
        verify(stockMovementRepository).save(any(StockMovement.class));
    }

    @Test
    void testFIFO_OldestLotConsumedFirst() {
        // Given: Three lots with different dates
        StockLot oldestLot = StockLot.builder()
                .id(1L)
                .lotNumber("LOT-001")
                .product(product)
                .remainingQuantity(30)
                .unitPrice(BigDecimal.valueOf(10))
                .entryDate(LocalDate.now().minusDays(20))
                .build();

        StockLot middleLot = StockLot.builder()
                .id(2L)
                .lotNumber("LOT-002")
                .product(product)
                .remainingQuantity(40)
                .unitPrice(BigDecimal.valueOf(11))
                .entryDate(LocalDate.now().minusDays(10))
                .build();

        StockLot newestLot = StockLot.builder()
                .id(3L)
                .lotNumber("LOT-003")
                .product(product)
                .remainingQuantity(50)
                .unitPrice(BigDecimal.valueOf(12))
                .entryDate(LocalDate.now().minusDays(5))
                .build();

        exitSlip = ExitSlip.builder()
                .id(1L)
                .slipNumber("BS-001")
                .status(ExitSlipStatus.BROUILLON)
                .workshop("Atelier A")
                .items(new ArrayList<>())
                .build();

        ExitSlipItem item = ExitSlipItem.builder()
                .product(product)
                .quantity(60) // Consumes oldest + part of middle
                .exitSlip(exitSlip)
                .build();
        exitSlip.getItems().add(item);

        when(exitSlipRepository.findById(1L)).thenReturn(Optional.of(exitSlip));
        when(stockLotRepository.findAvailableLotsByProductOrderByEntryDate(1L))
                .thenReturn(Arrays.asList(oldestLot, middleLot, newestLot));
        when(stockLotRepository.save(any(StockLot.class))).thenAnswer(i -> i.getArgument(0));
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(i -> i.getArgument(0));
        when(exitSlipRepository.save(any(ExitSlip.class))).thenAnswer(i -> i.getArgument(0));

        // When
        exitSlipService.validateExitSlip(1L);

        // Then
        assertEquals(0, oldestLot.getRemainingQuantity()); // Fully consumed
        assertEquals(10, middleLot.getRemainingQuantity()); // Partially consumed
        assertEquals(50, newestLot.getRemainingQuantity()); // Untouched
    }

    @Test
    void testValidateExitSlip_ChangesStatusToValidated() {
        // Given
        exitSlip = ExitSlip.builder()
                .id(1L)
                .slipNumber("BS-001")
                .status(ExitSlipStatus.BROUILLON)
                .workshop("Atelier A")
                .items(new ArrayList<>())
                .build();

        when(exitSlipRepository.findById(1L)).thenReturn(Optional.of(exitSlip));
        when(exitSlipRepository.save(any(ExitSlip.class))).thenAnswer(i -> i.getArgument(0));

        // When
        exitSlipService.validateExitSlip(1L);

        // Then
        assertEquals(ExitSlipStatus.VALIDE, exitSlip.getStatus());
        verify(exitSlipRepository).save(exitSlip);
    }

    @Test
    void testValidateExitSlip_OnlyDraftCanBeValidated() {
        // Given
        exitSlip = ExitSlip.builder()
                .id(1L)
                .status(ExitSlipStatus.VALIDE)
                .build();

        when(exitSlipRepository.findById(1L)).thenReturn(Optional.of(exitSlip));

        // When & Then
        assertThrows(IllegalStateException.class, () ->
                exitSlipService.validateExitSlip(1L)
        );
    }
}
