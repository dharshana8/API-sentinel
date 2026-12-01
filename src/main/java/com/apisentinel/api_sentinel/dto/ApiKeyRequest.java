package com.apisentinel.api_sentinel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ApiKeyRequest {

    @Schema(example = "Payment Service Key")
    @NotBlank(message = "API key name cannot be empty")
    @Size(max = 50, message = "API key name must not exceed 50 characters")
    private String keyName;

    @Schema(example = "30", description = "0 means never expires, maximum 365 days")
    @NotNull(message = "Validity days are required")
    @Min(value = 0, message = "Validity days cannot be negative")
    @Max(value = 365, message = "Validity cannot exceed 365 days")
    private Integer validityDays = 30;

    public String getKeyName() {
        return keyName;
    }

    public void setKeyName(String keyName) {
        this.keyName = keyName;
    }

    public Integer getValidityDays() {
        return validityDays;
    }

    public void setValidityDays(Integer validityDays) {
        this.validityDays = validityDays;
    }
}