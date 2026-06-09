package com.dto.request;

import com.entity.Role;
import lombok.Data;

@Data
public class UserRequest {

    private String username;
    private String password;
    private String fullName;
    private Role role;
}