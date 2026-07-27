package com.shelfies.backend.repository;

import com.shelfies.backend.entity.Product;
import com.shelfies.backend.entity.ScanHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScanHistoryRepository extends JpaRepository<ScanHistory, Long> {
}
