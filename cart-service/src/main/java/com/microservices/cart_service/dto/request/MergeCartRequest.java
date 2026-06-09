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
public class MergeCartRequest {
    @NotBlank(message = "targetCartId is required")
    private String targetCartId;
}
