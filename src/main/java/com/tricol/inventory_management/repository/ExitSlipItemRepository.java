package com.tricol.inventory_management.repository;

import com.tricol.inventory_management.model.ExitSlipItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExitSlipItemRepository extends JpaRepository<ExitSlipItem, Long> {
}
