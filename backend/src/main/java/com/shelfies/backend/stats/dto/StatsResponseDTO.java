package com.shelfies.backend.stats.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Numbers shown on the dashboard cards (same field names the frontend already uses)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsResponseDTO {

    private Long totalProducts;     // sum of all product counts (total items in stock)
    private Long uniqueProducts;    // number of different products
    private Long categories;        // number of categories that have products
    private Long lowStock;          // products with count <= 5
    private Long scannedToday;      // scans since midnight today
}
