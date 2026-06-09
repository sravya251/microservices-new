package com.microservices.cart_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservices.cart_service.dto.request.CartCreateRequest;
import com.microservices.cart_service.dto.request.CartItemRequest;
import com.microservices.cart_service.dto.request.CouponRequest;
import com.microservices.cart_service.dto.response.CartCalculationResponse;
import com.microservices.cart_service.dto.response.CartResponse;
import com.microservices.cart_service.service.CartService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CartController.class)
class CartControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CartService cartService;

    @Test
    void shouldCreateCartAndReturnResponse() throws Exception {
        CartCreateRequest request = CartCreateRequest.builder()
                .customerId("CUST1001")
                .currency("INR")
                .cartType("CUSTOMER")
                .items(List.of(CartItemRequest.builder()
                        .productId("PRODUCT1")
                        .sku("SKU1")
                        .productName("Test Product")
                        .quantity(2)
                        .unitPrice(125.0)
                        .build()))
                .build();

        CartResponse response = CartResponse.builder()
                .cartId(1)
                .customerId("CUST1001")
                .currency("INR")
                .cartType("CUSTOMER")
                .status("OPEN")
                .subTotal(250.0)
                .grandTotal(370.0)
                .build();

        Mockito.when(cartService.createCart(any(CartCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/carts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.customerId").value("CUST1001"))
                .andExpect(jsonPath("$.grandTotal").value(370.0));
    }

    @Test
    void shouldReturnCartDetailsForExistingCart() throws Exception {
        CartResponse response = CartResponse.builder()
                .cartId(1)
                .customerId("CUST1001")
                .currency("INR")
                .cartType("CUSTOMER")
                .status("OPEN")
                .subTotal(200.0)
                .grandTotal(236.0)
                .build();

        Mockito.when(cartService.findCartById(eq(1))).thenReturn(response);

        mockMvc.perform(get("/api/v1/carts/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.customerId").value("CUST1001"))
                .andExpect(jsonPath("$.subTotal").value(200.0));
    }

    @Test
    void shouldAddItemToCart() throws Exception {
        CartItemRequest itemRequest = CartItemRequest.builder()
                .productId("PRODUCT2")
                .sku("SKU2")
                .productName("Another Product")
                .quantity(1)
                .unitPrice(150.0)
                .build();

        CartResponse response = CartResponse.builder()
                .cartId(1)
                .customerId("CUST1001")
                .currency("INR")
                .cartType("CUSTOMER")
                .status("OPEN")
                .subTotal(150.0)
                .grandTotal(262.0)
                .build();

        Mockito.when(cartService.addItem(eq(1), any(CartItemRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/carts/1/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.grandTotal").value(262.0));
    }

    @Test
    void shouldUpdateCartItem() throws Exception {
        CartItemRequest itemRequest = CartItemRequest.builder()
                .productId("PRODUCT2")
                .sku("SKU2")
                .productName("Another Product")
                .quantity(3)
                .unitPrice(150.0)
                .build();

        CartResponse response = CartResponse.builder()
                .cartId(1)
                .customerId("CUST1001")
                .currency("INR")
                .cartType("CUSTOMER")
                .status("OPEN")
                .subTotal(450.0)
                .grandTotal(508.0)
                .build();

        Mockito.when(cartService.updateCartItem(eq(1), eq(10), any(CartItemRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/carts/1/items/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.subTotal").value(450.0));
    }

    @Test
    void shouldApplyCouponToCart() throws Exception {
        CouponRequest request = new CouponRequest("SUMMER50");

        CartResponse response = CartResponse.builder()
                .cartId(1)
                .customerId("CUST1001")
                .currency("INR")
                .cartType("CUSTOMER")
                .status("OPEN")
                .couponCode("SUMMER50")
                .discountValue(50.0)
                .subTotal(200.0)
                .grandTotal(258.0)
                .build();

        Mockito.when(cartService.applyCoupon(eq(1), any(CouponRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/carts/1/coupon")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.couponCode").value("SUMMER50"))
                .andExpect(jsonPath("$.discountValue").value(50.0));
    }

    @Test
    void shouldCalculateCartTotals() throws Exception {
        CartCalculationResponse response = CartCalculationResponse.builder()
                .cartId(1)
                .subTotal(200.0)
                .taxAmount(16.0)
                .deliveryCharge(100.0)
                .discountValue(0.0)
                .grandTotal(316.0)
                .build();

        Mockito.when(cartService.calculateCart(eq(1))).thenReturn(response);

        mockMvc.perform(post("/api/v1/carts/1/calculate")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cartId").value(1))
                .andExpect(jsonPath("$.grandTotal").value(316.0));
    }
}
