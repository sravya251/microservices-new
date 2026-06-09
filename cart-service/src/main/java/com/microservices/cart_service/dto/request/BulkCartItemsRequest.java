package com.microservices.cart_service.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class BulkCartItemsRequest {
    @NotEmpty(message = "items list must not be empty")
    private List<CartItemRequest> items;
}
