package com.microservices.order_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class OrderTrackingRequest {
    @NotBlank(message = "carrier is required")
    private String carrier;

    @NotBlank(message = "trackingNumber is required")
    private String trackingNumber;
}
