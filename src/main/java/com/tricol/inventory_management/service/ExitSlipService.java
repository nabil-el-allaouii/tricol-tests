package com.tricol.inventory_management.service;

import com.tricol.inventory_management.dto.request.create.ExitSlipCreateRequestDTO;
import com.tricol.inventory_management.dto.request.create.ExitSlipItemRequestDTO;
import com.tricol.inventory_management.dto.request.update.ExitSlipUpdateRequestDTO;
import com.tricol.inventory_management.dto.response.ExitSlipResponseDTO;
import com.tricol.inventory_management.enums.ExitSlipStatus;
import com.tricol.inventory_management.enums.MovementType;
import com.tricol.inventory_management.exception.ResourceNotFoundException;
import com.tricol.inventory_management.mapper.ExitSlipMapper;
import com.tricol.inventory_management.model.*;
import com.tricol.inventory_management.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ExitSlipService {

    private final ExitSlipRepository exitSlipRepository;
    private final ExitSlipItemRepository exitSlipItemRepository;
    private final ProductRepository productRepository;
    private final StockLotRepository stockLotRepository;
    private final StockMovementRepository stockMovementRepository;
    private final ExitSlipMapper exitSlipMapper;

    public ExitSlipResponseDTO createExitSlip(ExitSlipCreateRequestDTO requestDTO) {
        ExitSlip exitSlip = ExitSlip.builder()
                .slipNumber(generateSlipNumber())
                .exitDate(requestDTO.getExitDate())
                .workshop(requestDTO.getWorkshop())
                .reason(requestDTO.getReason())
                .status(ExitSlipStatus.BROUILLON)
                .notes(requestDTO.getNotes())
                .items(new ArrayList<>())
                .build();

        for (ExitSlipItemRequestDTO itemDTO : requestDTO.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product with id " + itemDTO.getProductId() + " not found"));

            ExitSlipItem item = ExitSlipItem.builder()
                    .exitSlip(exitSlip)
                    .product(product)
                    .quantity(itemDTO.getQuantity())
                    .build();

            exitSlip.getItems().add(item);
        }

        ExitSlip savedExitSlip = exitSlipRepository.save(exitSlip);
        log.info("Created exit slip: {} with status BROUILLON", savedExitSlip.getSlipNumber());

        return exitSlipMapper.toDTO(savedExitSlip);
    }

    @Transactional(readOnly = true)
    public ExitSlipResponseDTO findById(Long id) {
        ExitSlip exitSlip = exitSlipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exit slip with id " + id + " not found"));
        return exitSlipMapper.toDTO(exitSlip);
    }

    @Transactional(readOnly = true)
    public List<ExitSlipResponseDTO> findAll() {
        return exitSlipRepository.findAll().stream()
                .map(exitSlipMapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ExitSlipResponseDTO> findByWorkshop(String workshop) {
        return exitSlipRepository.findByWorkshop(workshop).stream()
                .map(exitSlipMapper::toDTO)
                .toList();
    }

    public ExitSlipResponseDTO updateExitSlip(Long id, ExitSlipUpdateRequestDTO requestDTO) {
        ExitSlip exitSlip = exitSlipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exit slip with id " + id + " not found"));

        if (exitSlip.getStatus() != ExitSlipStatus.BROUILLON) {
            throw new IllegalStateException("Only draft exit slips can be updated");
        }

        exitSlip.setExitDate(requestDTO.getExitDate());
        exitSlip.setWorkshop(requestDTO.getWorkshop());
        exitSlip.setReason(requestDTO.getReason());
        exitSlip.setNotes(requestDTO.getNotes());

        exitSlip.getItems().clear();

        for (ExitSlipItemRequestDTO itemDTO : requestDTO.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product with id " + itemDTO.getProductId() + " not found"));

            ExitSlipItem item = ExitSlipItem.builder()
                    .exitSlip(exitSlip)
                    .product(product)
                    .quantity(itemDTO.getQuantity())
                    .build();

            exitSlip.getItems().add(item);
        }

        ExitSlip updatedExitSlip = exitSlipRepository.save(exitSlip);
        log.info("Updated exit slip: {}", updatedExitSlip.getSlipNumber());

        return exitSlipMapper.toDTO(updatedExitSlip);
    }

    public ExitSlipResponseDTO validateExitSlip(Long id) {
        ExitSlip exitSlip = exitSlipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exit slip with id " + id + " not found"));

        if (exitSlip.getStatus() != ExitSlipStatus.BROUILLON) {
            throw new IllegalStateException("Only draft exit slips can be validated");
        }

        for (ExitSlipItem item : exitSlip.getItems()) {
            processStockExitFIFO(item, exitSlip);
        }

        exitSlip.setStatus(ExitSlipStatus.VALIDE);
        ExitSlip validatedExitSlip = exitSlipRepository.save(exitSlip);
        log.info("Validated exit slip: {}", validatedExitSlip.getSlipNumber());

        return exitSlipMapper.toDTO(validatedExitSlip);
    }

    public ExitSlipResponseDTO cancelExitSlip(Long id) {
        ExitSlip exitSlip = exitSlipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exit slip with id " + id + " not found"));

        if (exitSlip.getStatus() != ExitSlipStatus.BROUILLON) {
            throw new IllegalStateException("Only draft exit slips can be cancelled");
        }

        exitSlip.setStatus(ExitSlipStatus.ANNULE);
        ExitSlip cancelledExitSlip = exitSlipRepository.save(exitSlip);
        log.info("Cancelled exit slip: {}", cancelledExitSlip.getSlipNumber());

        return exitSlipMapper.toDTO(cancelledExitSlip);
    }

    private void processStockExitFIFO(ExitSlipItem item, ExitSlip exitSlip) {
        Product product = item.getProduct();
        int remainingQuantity = item.getQuantity();

        List<StockLot> availableLots = stockLotRepository.findAvailableLotsByProductOrderByEntryDate(product.getId());

        if (availableLots.isEmpty()) {
            throw new IllegalStateException("No stock available for product: " + product.getReference());
        }

        int totalAvailable = availableLots.stream()
                .mapToInt(StockLot::getRemainingQuantity)
                .sum();

        if (totalAvailable < remainingQuantity) {
            throw new IllegalStateException("Insufficient stock for product: " + product.getReference() +
                    ". Required: " + remainingQuantity + ", Available: " + totalAvailable);
        }

        for (StockLot lot : availableLots) {
            if (remainingQuantity <= 0) break;

            int quantityToTake = Math.min(remainingQuantity, lot.getRemainingQuantity());

            lot.setRemainingQuantity(lot.getRemainingQuantity() - quantityToTake);
            stockLotRepository.save(lot);

            StockMovement movement = StockMovement.builder()
                    .product(product)
                    .stockLot(lot)
                    .movementType(MovementType.SORTIE)
                    .quantity(quantityToTake)
                    .unitPrice(lot.getUnitPrice())
                    .reference("Bon de sortie #" + exitSlip.getSlipNumber())
                    .notes("Sortie vers atelier: " + exitSlip.getWorkshop() + " - Lot: " + lot.getLotNumber())
                    .build();

            stockMovementRepository.save(movement);

            remainingQuantity -= quantityToTake;

            log.info("FIFO exit: Product {} - Lot {} - Quantity: {} - Remaining in lot: {}",
                    product.getReference(), lot.getLotNumber(), quantityToTake, lot.getRemainingQuantity());
        }
    }

    private String generateSlipNumber() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String baseNumber = "BS-" + date;

        String slipNumber = baseNumber + "-001";
        int counter = 2;
        while (exitSlipRepository.existsBySlipNumber(slipNumber)) {
            slipNumber = baseNumber + "-" + String.format("%03d", counter);
            counter++;
        }

        return slipNumber;
    }
}
