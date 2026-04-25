package com.carrepair.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserResetPasswordRequest {

    @NotBlank(message = "newPassword is required")
    private String newPassword;
}
