package com.microservices.cart_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CheckoutRequest {
    @NotBlank(message = "paymentMethod is required")
    private String paymentMethod;

    @NotBlank(message = "deliveryType is required")
    private String deliveryType;

    @NotBlank(message = "deliveryAddress is required")
    private String deliveryAddress;
}
