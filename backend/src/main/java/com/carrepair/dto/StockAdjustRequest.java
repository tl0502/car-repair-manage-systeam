package com.carrepair.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StockAdjustRequest {

    @NotNull(message = "partId is required")
    private Long partId;

    @NotNull(message = "delta is required")
    @Min(value = 1, message = "delta must >= 1")
    private Integer delta;
}
