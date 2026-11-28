package com.shelfies.backend.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// One product as the frontend sees it
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponseDTO {

    private Long productId;
    private String name;
    private String category;
    private Integer classId;
    private Integer count;
    private LocalDateTime createdAt;
    private LocalDateTime lastUpdated;
}