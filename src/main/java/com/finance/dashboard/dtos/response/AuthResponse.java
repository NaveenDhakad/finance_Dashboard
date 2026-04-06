package com.finance.dashboard.dtos.response;

import com.finance.dashboard.entities.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class AuthResponse {

    private String token;
    private String username;
    private Role role;
    private String tokenType;
}
