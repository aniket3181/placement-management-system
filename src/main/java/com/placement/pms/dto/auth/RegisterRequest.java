package com.placement.pms.dto.auth;

import com.placement.pms.entity.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank private String username;
    @NotBlank @Size(min = 8) private String password;
    @NotNull private UserRole role;
}
