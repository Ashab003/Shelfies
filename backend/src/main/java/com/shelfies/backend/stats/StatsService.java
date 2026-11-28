package com.shelfies.backend.stats;

import com.shelfies.backend.history.ScanHistoryRepository;
import com.shelfies.backend.product.ProductRepository;
import com.shelfies.backend.stats.dto.StatsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StatsService {

    //product with this count or less is "low stock"
    private static final int LOW_STOCK_LIMIT = 5;

    private final ProductRepository productRepository;
    private final ScanHistoryRepository scanHistoryRepository;

    //Collects all dashboard numbers
    public StatsResponseDTO getStats() {

        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();

        return StatsResponseDTO.builder()
                .totalProducts(productRepository.sumAllCounts())
                .uniqueProducts(productRepository.count())
                .categories(productRepository.countDistinctCategories())
                .lowStock(productRepository.countByCountLessThanEqual(LOW_STOCK_LIMIT))
                .scannedToday(scanHistoryRepository.countByScannedAtAfter(startOfToday))
                .build();
    }
}
