package com.carrepair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SettleRequest {

    @NotNull(message = "orderId is required")
    private Long orderId;

    @NotNull(message = "operatorId is required")
    private Long operatorId;

    @NotBlank(message = "paymentMethod is required")
    private String paymentMethod;
}
