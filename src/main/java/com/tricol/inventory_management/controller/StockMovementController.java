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
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/stock/mouvements")
@RequiredArgsConstructor
public class StockMovementController {

    private final StockService stockService;

    @GetMapping
    public ResponseEntity<Page<StockMovement>> searchMovements(
            @RequestParam(required = false) Long produitId,
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) MovementType type,
            @RequestParam(required = false) String numeroLot,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFin,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("movementDate").descending());
        Page<StockMovement> movements = stockService.searchMovements(
                produitId, reference, type, numeroLot, dateDebut, dateFin, pageable);
        
        return ResponseEntity.ok(movements);
    }
}
