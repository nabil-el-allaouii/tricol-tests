package com.tricol.inventory_management.repository;

import com.tricol.inventory_management.model.Product;
import com.tricol.inventory_management.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long>, JpaSpecificationExecutor<StockMovement> {

    List<StockMovement> findByProductOrderByMovementDateDesc(Product product);

    List<StockMovement> findAllByOrderByMovementDateDesc();
}


