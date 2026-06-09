package com.microservices.order_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class OrderCheckoutRequest {
    @NotNull(message = "cartId is required")
    private Integer cartId;

    @NotBlank(message = "customerId is required")
    private String customerId;

    @NotBlank(message = "shippingAddress is required")
    private String shippingAddress;

    @NotBlank(message = "shippingType is required")
    private String shippingType;

    @NotBlank(message = "paymentMethod is required")
    private String paymentMethod;
}
