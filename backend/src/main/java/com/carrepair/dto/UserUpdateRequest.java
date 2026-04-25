package com.carrepair.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserUpdateRequest {

    @NotBlank(message = "fullName is required")
    private String fullName;

    @NotBlank(message = "role is required")
    private String role;

    @NotNull(message = "status is required")
    private Integer status;
}
