package com.microservices.cart_service.service;

import java.util.List;

import com.microservices.cart_service.dto.request.BulkCartItemsRequest;
import com.microservices.cart_service.dto.request.CartCreateRequest;
import com.microservices.cart_service.dto.request.CartItemRequest;
import com.microservices.cart_service.dto.request.CheckoutRequest;
import com.microservices.cart_service.dto.request.CouponRequest;
import com.microservices.cart_service.dto.request.MergeCartRequest;
import com.microservices.cart_service.dto.response.CartCalculationResponse;
import com.microservices.cart_service.dto.response.CartResponse;
import com.microservices.cart_service.dto.response.CheckoutResponse;
import com.microservices.cart_service.dto.response.DeliveryOptionResponse;

public interface CartService {
    CartResponse createCart(final CartCreateRequest request);
    CartResponse findCartById(final Integer cartId);
    CartResponse addItem(final Integer cartId, final CartItemRequest request);
    CartResponse updateCartItem(final Integer cartId, final Integer itemId, final CartItemRequest request);
    CartResponse incrementItem(final Integer cartId, final Integer itemId);
    CartResponse decrementItem(final Integer cartId, final Integer itemId);
    CartResponse removeItem(final Integer cartId, final Integer itemId);
    CartResponse clearCart(final Integer cartId);
    CartResponse applyCoupon(final Integer cartId, final CouponRequest request);
    CartResponse removeCoupon(final Integer cartId);
    CartCalculationResponse calculateCart(final Integer cartId);
    CartResponse mergeCart(final Integer sourceCartId, final MergeCartRequest request);
    List<DeliveryOptionResponse> getDeliveryOptions(final Integer cartId);
    CheckoutResponse checkout(final Integer cartId, final CheckoutRequest request);
    CartResponse saveForLater(final Integer cartId, final Integer itemId);
    CartResponse addBulkItems(final Integer cartId, final BulkCartItemsRequest request);
}
