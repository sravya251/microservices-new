package com.microservices.order_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CartTotalsResponse {
    private Integer cartId;
    private Double subTotal;
    private Double taxAmount;
    private Double deliveryCharge;
    private Double discountValue;
    private Double grandTotal;
}
