package com.finance.dashboard.dtos.request;

import com.finance.dashboard.entities.Role;
import com.finance.dashboard.entities.UserStatus;
import lombok.Data;

@Data
public class UpdateUserRequest {

    private Role role;

    private UserStatus status;
}
