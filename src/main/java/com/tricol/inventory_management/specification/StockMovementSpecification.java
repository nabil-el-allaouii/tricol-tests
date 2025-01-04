package com.tricol.inventory_management.specification;

import com.tricol.inventory_management.enums.MovementType;
import com.tricol.inventory_management.model.StockMovement;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class StockMovementSpecification {

    public static Specification<StockMovement> hasProductId(Long productId) {
        return (root, query, cb) -> productId == null ? null : cb.equal(root.get("product").get("id"), productId);
    }

    public static Specification<StockMovement> hasProductReference(String reference) {
        return (root, query, cb) -> reference == null ? null : cb.equal(root.get("product").get("reference"), reference);
    }

    public static Specification<StockMovement> hasMovementType(MovementType type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("movementType"), type);
    }

    public static Specification<StockMovement> hasLotNumber(String lotNumber) {
        return (root, query, cb) -> lotNumber == null ? null : cb.equal(root.get("stockLot").get("lotNumber"), lotNumber);
    }

    public static Specification<StockMovement> movementDateBetween(LocalDateTime startDate, LocalDateTime endDate) {
        return (root, query, cb) -> {
            if (startDate == null && endDate == null) return null;
            if (startDate != null && endDate != null) {
                return cb.between(root.get("movementDate"), startDate, endDate);
            }
            if (startDate != null) {
                return cb.greaterThanOrEqualTo(root.get("movementDate"), startDate);
            }
            return cb.lessThanOrEqualTo(root.get("movementDate"), endDate);
        };
    }
}
