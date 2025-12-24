package com.tricol.inventory_management.controller;

import com.tricol.inventory_management.dto.request.create.ExitSlipCreateRequestDTO;
import com.tricol.inventory_management.dto.request.update.ExitSlipUpdateRequestDTO;
import com.tricol.inventory_management.dto.response.ExitSlipResponseDTO;
import com.tricol.inventory_management.service.ExitSlipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/bons-sortie")
@RequiredArgsConstructor
public class ExitSlipController {

    private final ExitSlipService exitSlipService;

    @GetMapping
    @PreAuthorize("hasAuthority('EXIT_SLIP_READ')")
    public ResponseEntity<List<ExitSlipResponseDTO>> getAllExitSlips() {
        return ResponseEntity.ok(exitSlipService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('EXIT_SLIP_READ')")
    public ResponseEntity<ExitSlipResponseDTO> getExitSlipById(@PathVariable Long id) {
        return ResponseEntity.ok(exitSlipService.findById(id));
    }

    @GetMapping("/atelier/{atelier}")
    @PreAuthorize("hasAuthority('EXIT_SLIP_READ')")
    public ResponseEntity<List<ExitSlipResponseDTO>> getExitSlipsByWorkshop(@PathVariable String atelier) {
        return ResponseEntity.ok(exitSlipService.findByWorkshop(atelier));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('EXIT_SLIP_CREATE')")
    public ResponseEntity<ExitSlipResponseDTO> createExitSlip(@Valid @RequestBody ExitSlipCreateRequestDTO request) {
        ExitSlipResponseDTO response = exitSlipService.createExitSlip(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('EXIT_SLIP_UPDATE')")
    public ResponseEntity<ExitSlipResponseDTO> updateExitSlip(
            @PathVariable Long id,
            @Valid @RequestBody ExitSlipUpdateRequestDTO request) {
        return ResponseEntity.ok(exitSlipService.updateExitSlip(id, request));
    }

    @PutMapping("/{id}/valider")
    @PreAuthorize("hasAuthority('EXIT_SLIP_VALIDATE')")
    public ResponseEntity<ExitSlipResponseDTO> validateExitSlip(@PathVariable Long id) {
        return ResponseEntity.ok(exitSlipService.validateExitSlip(id));
    }

    @PutMapping("/{id}/annuler")
    @PreAuthorize("hasAuthority('EXIT_SLIP_CANCEL')")
    public ResponseEntity<ExitSlipResponseDTO> cancelExitSlip(@PathVariable Long id) {
        return ResponseEntity.ok(exitSlipService.cancelExitSlip(id));
    }
}
