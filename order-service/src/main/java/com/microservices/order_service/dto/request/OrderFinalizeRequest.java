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
public class OrderFinalizeRequest {
    @NotNull(message = "orderId is required")
    private Integer orderId;

    @NotBlank(message = "paymentTransactionId is required")
    private String paymentTransactionId;

    @NotBlank(message = "paymentMethod is required")
    private String paymentMethod;
}
