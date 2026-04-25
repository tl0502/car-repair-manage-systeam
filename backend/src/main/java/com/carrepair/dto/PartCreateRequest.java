package com.carrepair.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PartCreateRequest {

    @NotBlank(message = "partCode is required")
    private String partCode;

    @NotBlank(message = "partName is required")
    private String partName;

    @NotNull(message = "unitPrice is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "unitPrice must > 0")
    private BigDecimal unitPrice;

    @NotNull(message = "stockQty is required")
    @Min(value = 0, message = "stockQty must >= 0")
    private Integer stockQty;

    @NotNull(message = "minStock is required")
    @Min(value = 0, message = "minStock must >= 0")
    private Integer minStock;
}
