package com.microservices.cart_service.mapper;

import com.microservices.cart_service.dto.request.CartItemRequest;
import com.microservices.cart_service.dto.response.CartItemResponse;
import com.microservices.cart_service.dto.response.CartResponse;
import com.microservices.cart_service.entity.Cart;
import com.microservices.cart_service.entity.CartItem;

import java.util.List;
import java.util.stream.Collectors;

public interface CartMapper {
    static CartResponse map(final Cart cart) {
        if (cart == null) {
            return null;
        }

        return CartResponse.builder()
                .cartId(cart.getCartId())
                .customerId(cart.getCustomerId())
                .currency(cart.getCurrency())
                .cartType(cart.getCartType())
                .status(cart.getStatus())
                .couponCode(cart.getCouponCode())
                .discountValue(cart.getDiscountValue())
                .deliveryCharge(cart.getDeliveryCharge())
                .subTotal(cart.getSubTotal())
                .taxAmount(cart.getTaxAmount())
                .grandTotal(cart.getGrandTotal())
                .items(mapItems(cart.getItems()))
                .build();
    }

    static List<CartItemResponse> mapItems(final java.util.Set<CartItem> items) {
        if (items == null) {
            return null;
        }
        return items.stream()
                .map(CartMapper::mapItem)
                .collect(Collectors.toList());
    }

    static CartItemResponse mapItem(final CartItem item) {
        if (item == null) {
            return null;
        }
        return CartItemResponse.builder()
                .itemId(item.getItemId())
                .productId(item.getProductId())
                .sku(item.getSku())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .savedForLater(item.getSavedForLater())
                .build();
    }

    static CartItem toItem(final CartItemRequest request) {
        if (request == null) {
            return null;
        }
        return CartItem.builder()
                .productId(request.getProductId())
                .sku(request.getSku())
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .unitPrice(request.getUnitPrice())
                .savedForLater(false)
                .build();
    }
}
