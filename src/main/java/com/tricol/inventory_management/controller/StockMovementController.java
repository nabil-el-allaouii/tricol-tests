package com.tricol.inventory_management.controller;

import com.tricol.inventory_management.enums.MovementType;
import com.tricol.inventory_management.model.StockMovement;
import com.tricol.inventory_management.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/stock/mouvements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockService stockService;

    @GetMapping
    @PreAuthorize("hasAuthority('STOCK_MOVEMENT_READ')")
    public ResponseEntity<Page<StockMovement>> searchMovements(
            @RequestParam(name = "productId",required = false) Long productId,
            @RequestParam(name = "reference",required = false) String reference,
            @RequestParam(name = "type",required = false) MovementType type,
            @RequestParam(name = "lotNumber",required = false) String lotNumber,
            @RequestParam(name = "startDate",required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(name = "endDate",required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("movementDate").descending());
        Page<StockMovement> movements = stockService.searchMovements(
                productId, reference, type, lotNumber, startDate, endDate, pageable);
        
        return ResponseEntity.ok(movements);
    }
}
