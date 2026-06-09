package com.microservices.order_service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CartCheckoutRequest {
    private String paymentMethod;
    private String deliveryType;
    private String deliveryAddress;
}
