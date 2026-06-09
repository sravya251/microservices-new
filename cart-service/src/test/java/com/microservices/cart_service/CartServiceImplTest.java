package com.microservices.cart_service;

import com.microservices.cart_service.dto.request.BulkCartItemsRequest;
import com.microservices.cart_service.dto.request.CartCreateRequest;
import com.microservices.cart_service.dto.request.CartItemRequest;
import com.microservices.cart_service.dto.request.CouponRequest;
import com.microservices.cart_service.dto.response.CartCalculationResponse;
import com.microservices.cart_service.dto.response.CartResponse;
import com.microservices.cart_service.entity.Cart;
import com.microservices.cart_service.entity.CartItem;
import com.microservices.cart_service.repository.CartRepository;
import com.microservices.cart_service.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = Cart.builder()
                .cartId(1)
                .customerId("CUST1001")
                .currency("INR")
                .cartType("CUSTOMER")
                .status("OPEN")
                .discountValue(0.0)
                .deliveryCharge(100.0)
                .build();

        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldCreateCartWithItems() {
        CartItemRequest itemRequest = CartItemRequest.builder()
                .productId("PRODUCT1")
                .sku("SKU1")
                .productName("Test Product")
                .unitPrice(100.0)
                .quantity(2)
                .build();

        CartCreateRequest request = CartCreateRequest.builder()
                .customerId("CUST1001")
                .currency("INR")
                .cartType("CUSTOMER")
                .items(List.of(itemRequest))
                .build();

        CartResponse response = cartService.createCart(request);

        assertNotNull(response);
        assertEquals("CUST1001", response.getCustomerId());
        assertEquals(1, response.getItems().size());
        assertEquals(284.0, response.getGrandTotal());
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void shouldIncrementCartItemQuantity() {
        CartItem item = CartItem.builder()
                .itemId(10)
                .sku("SKU1")
                .quantity(1)
                .unitPrice(100.0)
                .productName("Test Product")
                .build();
        cart.addItem(item);
        when(cartRepository.findById(1)).thenReturn(Optional.of(cart));

        CartResponse response = cartService.incrementItem(1, 10);

        assertEquals(2, response.getItems().get(0).getQuantity());
        assertEquals(316.0, response.getGrandTotal());
    }

    @Test
    void shouldApplyCouponToCart() {
        CartItem item = CartItem.builder()
                .itemId(10)
                .sku("SKU1")
                .quantity(1)
                .unitPrice(100.0)
                .productName("Test Product")
                .build();
        cart.addItem(item);
        when(cartRepository.findById(1)).thenReturn(Optional.of(cart));

        CartResponse response = cartService.applyCoupon(1, new CouponRequest("SUMMER50"));

        assertEquals("SUMMER50", response.getCouponCode());
        assertEquals(158.0, response.getGrandTotal());
    }

    @Test
    void shouldCalculateCartTotals() {
        CartItem item = CartItem.builder()
                .itemId(10)
                .sku("SKU1")
                .quantity(3)
                .unitPrice(100.0)
                .productName("Test Product")
                .build();
        cart.addItem(item);
        doReturn(Optional.of(cart)).when(cartRepository).findById(1);

        CartCalculationResponse calculation = cartService.calculateCart(1);

        assertNotNull(calculation);
        assertEquals(300.0, calculation.getSubTotal());
        assertEquals(24.0, calculation.getTaxAmount());
        assertEquals(100.0, calculation.getDeliveryCharge());
        assertEquals(424.0, calculation.getGrandTotal());
    }

    @Test
    void shouldAddBulkItemsToCart() {
        CartItemRequest itemRequest = CartItemRequest.builder()
                .productId("PRODUCT1")
                .sku("SKU1")
                .productName("Test Product")
                .unitPrice(50.0)
                .quantity(2)
                .build();
        when(cartRepository.findById(1)).thenReturn(Optional.of(cart));

        BulkCartItemsRequest request = BulkCartItemsRequest.builder()
                .items(List.of(itemRequest))
                .build();

        CartResponse response = cartService.addBulkItems(1, request);

        assertEquals(1, response.getItems().size());
        assertEquals(100.0, response.getSubTotal());
        assertEquals(108.0, response.getGrandTotal());
    }
}
