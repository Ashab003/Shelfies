package com.shelfies.backend.history;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ScanHistoryRepository extends JpaRepository<ScanHistory, Long> {

    // Latest scans first; Pageable is only used to limit how many rows come back
    List<ScanHistory> findAllByOrderByScannedAtDesc(Pageable pageable);

    // Latest scans of one product
    List<ScanHistory> findByProductIdOrderByScannedAtDesc(Long productId, Pageable pageable);

    // How many scans happened after the given time (used for "scanned today")
    long countByScannedAtAfter(LocalDateTime time);

    // Removes all scans of a product (needed before deleting the product itself)
    void deleteByProductId(Long productId);
}
