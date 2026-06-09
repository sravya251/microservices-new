package com.microservices.cart_service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class CartCreateRequest {
    @NotBlank(message = "customerId is required")
    private String customerId;

    @NotBlank(message = "currency is required")
    private String currency;

    @NotBlank(message = "cartType is required")
    private String cartType;

    @NotNull(message = "items list must not be null")
    private List<CartItemRequest> items;
}
