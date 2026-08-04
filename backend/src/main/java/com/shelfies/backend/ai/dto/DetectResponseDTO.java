package com.shelfies.backend.ai.dto;

import lombok.Data;

@Data
public class DetectResponseDTO {

    private Boolean success;

    private Integer classId;

    private String productName;

    private String category;

    private Double confidence;

}
