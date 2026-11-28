package com.shelfies.backend.history.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// One row of scan history sent to the frontend
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScanHistoryResponseDTO {

    private Long id;
    private Long productId;
    private String productName;
    private Double confidence;      // percentage, e.g. 87.5
    private String scannedBy;       // username, or null if scanned without login
    private LocalDateTime scannedAt;
}
