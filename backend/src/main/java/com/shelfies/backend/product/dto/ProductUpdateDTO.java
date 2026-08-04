package com.shelfies.backend.product.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ProductUpdateDTO {

    @Min(0)
    private Integer count;

}