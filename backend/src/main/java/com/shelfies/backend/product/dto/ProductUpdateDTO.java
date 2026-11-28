package com.shelfies.backend.product.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductUpdateDTO {

    @NotNull(message = "Count is required")
    @Min(value = 0, message = "Count cannot be negative")
    private Integer count;

}
