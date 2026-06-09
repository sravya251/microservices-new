package com.microservices.order_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class OrderItemResponse {
    private Integer itemId;
    private String productId;
    private String sku;
    private String productName;
    private Integer quantity;
    private Double unitPrice;
}
