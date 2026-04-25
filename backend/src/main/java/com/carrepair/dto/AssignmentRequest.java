package com.carrepair.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignmentRequest {

    @NotNull(message = "orderId is required")
    private Long orderId;

    @NotNull(message = "technicianId is required")
    private Long technicianId;
}
