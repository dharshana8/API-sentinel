package com.apisentinel.api_sentinel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EndpointUsageResponse {

    private String endpoint;
    private String httpMethod;
    private long requestCount;
}
