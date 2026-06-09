package com.microservices.cart_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class DeliveryOptionResponse {
    private String deliveryType;
    private String description;
    private Double charge;
    private String estimatedDelivery;
}
