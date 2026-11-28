package com.shelfies.backend.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

//What the frontend gets back after a scan, the detected product and its new stock count
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScanProductResponseDTO {

    private Boolean success;
    private Long productId;
    private String productName;
    private String category;
    private Double confidence;   // already a percentage (e.g. 87.5), Python sends it like that
    private Integer currentCount;
}
