package com.tricol.inventory_management.controller;

import com.tricol.inventory_management.dto.request.create.SupplierOrderRequestDTO;
import com.tricol.inventory_management.dto.request.update.SupplierOrderUpdateDTO;
import com.tricol.inventory_management.dto.response.SupplierOrderResponseDTO;
import com.tricol.inventory_management.dto.response.SupplierResponseDTO;
import com.tricol.inventory_management.model.StockMovement;
import com.tricol.inventory_management.model.SupplierOrder;
import com.tricol.inventory_management.repository.StockMovementRepository;
import com.tricol.inventory_management.service.SupplierOrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/supplier-orders")
public class SupplierOrderController {

    private final SupplierOrderService supplierOrderService;

    public SupplierOrderController(SupplierOrderService supplierOrderService) {
        this.supplierOrderService = supplierOrderService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('SUPPLIER_ORDER_READ')")
    public ResponseEntity<List<SupplierOrderResponseDTO>> getAllOrders() {
        return ResponseEntity.ok(supplierOrderService.getAllOrders());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('SUPPLIER_ORDER_READ')")
    public ResponseEntity<SupplierOrderResponseDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(supplierOrderService.getOrderById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SUPPLIER_ORDER_CREATE')")
    public ResponseEntity<SupplierOrderResponseDTO> createOrder(@RequestBody SupplierOrderRequestDTO request){
        return ResponseEntity.status(HttpStatus.CREATED).body(supplierOrderService.createOrder(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SUPPLIER_ORDER_UPDATE')")
    public ResponseEntity<SupplierOrderResponseDTO> updateOrder(@PathVariable Long id,@Valid @RequestBody SupplierOrderUpdateDTO request){
        return ResponseEntity.ok(supplierOrderService.updateOrder(id, request));
    }

    @PutMapping("/{id}/validate")
    @PreAuthorize("hasAuthority('SUPPLIER_ORDER_VALIDATE')")
    public ResponseEntity<SupplierOrderResponseDTO> validateOrder(@PathVariable Long id) {
        return ResponseEntity.ok(supplierOrderService.validateOrder(id));
    }

    @PutMapping("/{id}/receive")
    @PreAuthorize("hasAuthority('SUPPLIER_ORDER_RECEIVE')")
    public ResponseEntity<SupplierOrderResponseDTO> receiveOrder(@PathVariable Long id) {
        return ResponseEntity.ok(supplierOrderService.receiveOrder(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SUPPLIER_ORDER_DELETE')")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id){
        supplierOrderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

}
