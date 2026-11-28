package com.shelfies.backend.history;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ScanHistoryRepository extends JpaRepository<ScanHistory, Long> {

    //latest scans first, Pageable is only used to limit how many rows come back
    List<ScanHistory> findAllByOrderByScannedAtDesc(Pageable pageable);

    //latest scans of one product
    List<ScanHistory> findByProductIdOrderByScannedAtDesc(Long productId, Pageable pageable);

    //how many scans happened after the given time (used for "scanned today")
    long countByScannedAtAfter(LocalDateTime time);

    //removes all scans of a product (needed before deleting the product itself)
    void deleteByProductId(Long productId);

    //keeps a deleted user's scans but sets their USER_ID to null
    @Modifying
    @Query("UPDATE ScanHistory s SET s.user = null WHERE s.user.id = :userId")
    void unlinkUser(Long userId);
}
