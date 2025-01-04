package com.tricol.inventory_management.service;

import com.tricol.inventory_management.enums.MovementType;
import com.tricol.inventory_management.model.*;
import com.tricol.inventory_management.repository.StockLotRepository;
import com.tricol.inventory_management.repository.StockMovementRepository;
import com.tricol.inventory_management.specification.StockMovementSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class StockService {


    private final StockLotRepository stockLotRepository;
    private final StockMovementRepository stockMovementRepository;


    public void processStockEntry(SupplierOrder supplierOrder) {
        log.info("Processing stock entry for order ID: {}", supplierOrder.getId());

        for (SupplierOrderItem item : supplierOrder.getItems()) {

            String lotNumber = generateLotNumber(item.getProduct(), supplierOrder);

            StockLot stockLot = StockLot.builder()
                    .lotNumber(lotNumber)
                    .product(item.getProduct())
                    .supplierOrder(supplierOrder)
                    .initialQuantity(item.getQuantity())
                    .remainingQuantity(item.getQuantity())
                    .unitPrice(item.getUnitPrice())
                    .entryDate(supplierOrder.getOrderDate())
                    .build();

            stockLotRepository.save(stockLot);
            log.info("Created stock lot: {} for product: {} with quantity: {}",
                    lotNumber, item.getProduct().getReference(), item.getQuantity());

            StockMovement movement = StockMovement.builder()
                    .product(item.getProduct())
                    .stockLot(stockLot)
                    .movementType(MovementType.ENTREE)
                    .quantity(item.getQuantity())
                    .unitPrice(item.getUnitPrice())
                    .supplierOrder(supplierOrder)
                    .reference("Réception commande #" + supplierOrder.getId())
                    .notes("Entrée de stock - Lot: " + lotNumber)
                    .build();

            stockMovementRepository.save(movement);
        }

        log.info("Stock entry processed successfully for order ID: {}", supplierOrder.getId());
    }

    private String generateLotNumber(Product product, SupplierOrder supplierOrder) {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String baseNumber = String.format("LOT-%s-%s-%d",
                product.getReference(),
                date,
                supplierOrder.getId());

        String lotNumber = baseNumber;
        int counter = 1;
        while (stockLotRepository.existsByLotNumber(lotNumber)) {
            lotNumber = baseNumber + "-" + counter;
            counter++;
        }

        return lotNumber;
    }

    public List<StockMovement> getAllMovements() {
        return stockMovementRepository.findAllByOrderByMovementDateDesc();
    }

    public BigDecimal calculateStockValuation() {
        List<StockLot> allLots = stockLotRepository.findAll();
        return allLots.stream()
                .map(lot -> lot.getUnitPrice().multiply(BigDecimal.valueOf(lot.getRemainingQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateStockValuationByProduct(Long productId) {
        List<StockLot> productLots = stockLotRepository.findAvailableLotsByProductOrderByEntryDate(productId);
        return productLots.stream()
                .map(lot -> lot.getUnitPrice().multiply(BigDecimal.valueOf(lot.getRemainingQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional(readOnly = true)
    public Page<StockMovement> searchMovements(
            Long productId,
            String reference,
            MovementType type,
            String lotNumber,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable) {
        
        Specification<StockMovement> spec = Specification.where(StockMovementSpecification.hasProductId(productId))
                .and(StockMovementSpecification.hasProductReference(reference))
                .and(StockMovementSpecification.hasMovementType(type))
                .and(StockMovementSpecification.hasLotNumber(lotNumber))
                .and(StockMovementSpecification.movementDateBetween(startDate, endDate));
        
        return stockMovementRepository.findAll(spec, pageable);
    }
}


