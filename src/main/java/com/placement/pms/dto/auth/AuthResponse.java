package com.placement.pms.dto.auth;

import com.placement.pms.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private String username;
    private UserRole role;
}
