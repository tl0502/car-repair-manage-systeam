package com.carrepair.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RepairOrderCreateRequest {

    @NotNull(message = "vehicleId is required")
    private Long vehicleId;

    @NotBlank(message = "symptom is required")
    private String symptom;

    @Future(message = "estimatedDelivery must be future time")
    private LocalDateTime estimatedDelivery;

    @NotNull(message = "adviserId is required")
    private Long adviserId;
}
