package com.dto.request;

import lombok.Data;

@Data
public class ForgotPasswordRequest {
    private String username; // email hoặc phone
}