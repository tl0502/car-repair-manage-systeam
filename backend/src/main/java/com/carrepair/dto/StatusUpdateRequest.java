package com.carrepair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {

    @NotNull(message = "orderId is required")
    private Long orderId;

    @NotBlank(message = "status is required")
    private String status;
}
