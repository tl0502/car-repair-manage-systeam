package com.carrepair.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MaterialIssueRequest {

    @NotNull(message = "orderId is required")
    private Long orderId;

    @NotNull(message = "partId is required")
    private Long partId;

    @NotNull(message = "quantity is required")
    @Min(value = 1, message = "quantity must >= 1")
    private Integer quantity;

    @NotNull(message = "operatorId is required")
    private Long operatorId;
}
