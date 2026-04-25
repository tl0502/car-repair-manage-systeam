package com.carrepair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VehicleCreateRequest {

    @NotNull(message = "customerId is required")
    private Long customerId;

    @NotBlank(message = "plateNo is required")
    private String plateNo;

    private String vin;

    @NotBlank(message = "brand is required")
    private String brand;

    @NotBlank(message = "model is required")
    private String model;

    private Integer manufactureYear;
}
