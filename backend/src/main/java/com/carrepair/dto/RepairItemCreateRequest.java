package com.carrepair.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RepairItemCreateRequest {

    @NotNull(message = "orderId is required")
    private Long orderId;

    @NotBlank(message = "itemName is required")
    private String itemName;

    @NotNull(message = "laborHours is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "laborHours must > 0")
    private BigDecimal laborHours;

    @NotNull(message = "laborFee is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "laborFee must > 0")
    private BigDecimal laborFee;

    private String remark;
}
