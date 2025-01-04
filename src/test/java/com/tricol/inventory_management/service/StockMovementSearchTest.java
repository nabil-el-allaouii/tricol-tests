package com.tricol.inventory_management.service;

import com.tricol.inventory_management.enums.MovementType;
import com.tricol.inventory_management.model.Product;
import com.tricol.inventory_management.model.StockLot;
import com.tricol.inventory_management.model.StockMovement;
import com.tricol.inventory_management.repository.StockLotRepository;
import com.tricol.inventory_management.repository.StockMovementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockMovementSearchTest {

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private StockLotRepository stockLotRepository;

    @InjectMocks
    private StockService stockService;

    @Test
    void testSearchMovements_ByProductId() {
        // Given
        Product product = new Product();
        product.setId(1L);

        StockMovement movement1 = StockMovement.builder()
                .id(1L)
                .product(product)
                .movementType(MovementType.ENTREE)
                .quantity(100)
                .build();

        StockMovement movement2 = StockMovement.builder()
                .id(2L)
                .product(product)
                .movementType(MovementType.SORTIE)
                .quantity(50)
                .build();

        List<StockMovement> movements = Arrays.asList(movement1, movement2);
        Page<StockMovement> page = new PageImpl<>(movements);
        Pageable pageable = PageRequest.of(0, 10);

        when(stockMovementRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        Page<StockMovement> result = stockService.searchMovements(1L, null, null, null, null, null, pageable);

        // Then
        assertEquals(2, result.getContent().size());
    }

    @Test
    void testSearchMovements_ByMovementType() {
        // Given
        StockMovement movement = StockMovement.builder()
                .id(1L)
                .movementType(MovementType.SORTIE)
                .quantity(50)
                .build();

        Page<StockMovement> page = new PageImpl<>(List.of(movement));
        Pageable pageable = PageRequest.of(0, 10);

        when(stockMovementRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        Page<StockMovement> result = stockService.searchMovements(null, null, MovementType.SORTIE, null, null, null, pageable);

        // Then
        assertEquals(1, result.getContent().size());
        assertEquals(MovementType.SORTIE, result.getContent().get(0).getMovementType());
    }

    @Test
    void testSearchMovements_ByDateRange() {
        // Given
        LocalDateTime start = LocalDateTime.now().minusDays(7);
        LocalDateTime end = LocalDateTime.now();

        StockMovement movement = StockMovement.builder()
                .id(1L)
                .movementType(MovementType.ENTREE)
                .quantity(100)
                .build();

        Page<StockMovement> page = new PageImpl<>(List.of(movement));
        Pageable pageable = PageRequest.of(0, 10);

        when(stockMovementRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        Page<StockMovement> result = stockService.searchMovements(null, null, null, null, start, end, pageable);

        // Then
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testSearchMovements_WithPagination() {
        // Given
        List<StockMovement> movements = Arrays.asList(
                StockMovement.builder().id(1L).build(),
                StockMovement.builder().id(2L).build(),
                StockMovement.builder().id(3L).build()
        );

        Page<StockMovement> page = new PageImpl<>(movements.subList(0, 2), PageRequest.of(0, 2), 3);

        when(stockMovementRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        Page<StockMovement> result = stockService.searchMovements(null, null, null, null, null, null, PageRequest.of(0, 2));

        // Then
        assertEquals(2, result.getContent().size());
        assertEquals(3, result.getTotalElements());
        assertEquals(2, result.getTotalPages());
    }

    @Test
    void testSearchMovements_MultiCriteria() {
        // Given
        Product product = new Product();
        product.setId(1L);
        product.setReference("PROD001");

        StockLot lot = StockLot.builder()
                .lotNumber("LOT-001")
                .build();

        StockMovement movement = StockMovement.builder()
                .id(1L)
                .product(product)
                .stockLot(lot)
                .movementType(MovementType.ENTREE)
                .quantity(100)
                .build();

        Page<StockMovement> page = new PageImpl<>(List.of(movement));
        Pageable pageable = PageRequest.of(0, 10);

        when(stockMovementRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        Page<StockMovement> result = stockService.searchMovements(
                1L, "PROD001", MovementType.ENTREE, "LOT-001", null, null, pageable);

        // Then
        assertEquals(1, result.getContent().size());
    }
}
