package com.apisentinel.api_sentinel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {

    private String token;

    private String tokenType;

    private String message;
}