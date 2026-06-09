package com.microservices.order_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CartResponse {
    private Integer cartId;
    private String customerId;
    private String currency;
    private String cartType;
    private String status;
    private String couponCode;
    private Double discountValue;
    private Double deliveryCharge;
    private Double subTotal;
    private Double taxAmount;
    private Double grandTotal;
    private List<CartItemResponse> items;
}
