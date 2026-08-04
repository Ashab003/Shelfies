package com.shelfies.backend.ai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DetectRequestDTO {

    @NotBlank
    private String image;

}