package com.microservices.order_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class OrderResponse {
    private Integer orderId;
    private Integer cartId;
    private String customerId;
    private String status;
    private String paymentMethod;
    private String paymentTransactionId;
    private String shippingAddress;
    private String shippingType;
    private Double subTotal;
    private Double taxAmount;
    private Double deliveryCharge;
    private Double discountValue;
    private Double grandTotal;
    private Integer totalItems;
    private String trackingNumber;
    private String carrier;
    private String returnStatus;
    private String returnReason;
    private Instant createdAt;
    private Instant updatedAt;
    private List<OrderItemResponse> items;
}
