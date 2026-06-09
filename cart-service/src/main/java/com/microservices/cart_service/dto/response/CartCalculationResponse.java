package com.microservices.cart_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CartCalculationResponse {
    private Integer cartId;
    private Double subTotal;
    private Double taxAmount;
    private Double deliveryCharge;
    private Double discountValue;
    private Double grandTotal;
}
