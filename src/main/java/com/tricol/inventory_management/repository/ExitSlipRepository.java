package com.tricol.inventory_management.repository;

import com.tricol.inventory_management.model.ExitSlip;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExitSlipRepository extends JpaRepository<ExitSlip, Long> {
    List<ExitSlip> findByWorkshop(String workshop);
    boolean existsBySlipNumber(String slipNumber);
}
