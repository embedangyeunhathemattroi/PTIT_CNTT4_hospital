package com.dto.response;

import com.entity.Role;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String fullName;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;
}