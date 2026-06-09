package com.microservices.order_service;

import com.microservices.order_service.client.CartServiceClient;
import com.microservices.order_service.dto.request.OrderCheckoutRequest;
import com.microservices.order_service.dto.request.OrderFinalizeRequest;
import com.microservices.order_service.dto.request.OrderStatusRequest;
import com.microservices.order_service.dto.request.OrderTrackingRequest;
import com.microservices.order_service.dto.response.CartItemResponse;
import com.microservices.order_service.dto.response.CartResponse;
import com.microservices.order_service.dto.response.CartTotalsResponse;
import com.microservices.order_service.dto.response.OrderResponse;
import com.microservices.order_service.entity.Order;
import com.microservices.order_service.entity.OrderItem;
import com.microservices.order_service.repository.OrderRepository;
import com.microservices.order_service.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartServiceClient cartServiceClient;

    @InjectMocks
    private OrderServiceImpl orderService;

    private CartResponse cartResponse;

    @BeforeEach
    void setUp() {
        cartResponse = CartResponse.builder()
                .cartId(100)
                .customerId("CUST1001")
                .currency("INR")
                .cartType("CUSTOMER")
                .status("OPEN")
                .subTotal(200.0)
                .taxAmount(16.0)
                .deliveryCharge(100.0)
                .discountValue(0.0)
                .grandTotal(316.0)
                .items(List.of(CartItemResponse.builder()
                        .itemId(1)
                        .productId("PROD1")
                        .sku("SKU1")
                        .productName("Test Product")
                        .quantity(2)
                        .unitPrice(100.0)
                        .savedForLater(false)
                        .build()))
                .build();

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldCreatePendingOrderFromCartCheckout() {
        when(cartServiceClient.fetchCart(100)).thenReturn(cartResponse);
        when(cartServiceClient.calculateCart(100)).thenReturn(CartTotalsResponse.builder()
                .cartId(100)
                .subTotal(200.0)
                .taxAmount(16.0)
                .deliveryCharge(100.0)
                .discountValue(0.0)
                .grandTotal(316.0)
                .build());

        OrderResponse response = orderService.checkout(OrderCheckoutRequest.builder()
                .cartId(100)
                .customerId("CUST1001")
                .shippingAddress("123 Test St")
                .shippingType("STANDARD")
                .paymentMethod("UPI")
                .build());

        assertNotNull(response);
        assertEquals("PENDING", response.getStatus());
        assertEquals(316.0, response.getGrandTotal());
        assertEquals(2, response.getTotalItems());
    }

    @Test
    void shouldFinalizePendingOrder() {
        Order order = Order.builder()
                .orderId(1)
                .cartId(100)
                .customerId("CUST1001")
                .status("PENDING")
                .paymentMethod("UPI")
                .shippingAddress("123 Test St")
                .shippingType("STANDARD")
                .subTotal(200.0)
                .taxAmount(16.0)
                .deliveryCharge(100.0)
                .discountValue(0.0)
                .grandTotal(316.0)
                .totalItems(2)
                .build();

        doReturn(Optional.of(order)).when(orderRepository).findById(1);
        when(cartServiceClient.checkoutCart(eq(100), any())).thenReturn(cartResponse);

        OrderResponse response = orderService.finalizeOrder(OrderFinalizeRequest.builder()
                .orderId(1)
                .paymentTransactionId("TXN100")
                .paymentMethod("UPI")
                .build());

        assertNotNull(response);
        assertEquals("PLACED", response.getStatus());
        assertEquals("TXN100", response.getPaymentTransactionId());
    }

    @Test
    void shouldUpdateOrderStatus() {
        Order order = Order.builder()
                .orderId(1)
                .status("PENDING")
                .build();
        doReturn(Optional.of(order)).when(orderRepository).findById(1);

        assertEquals("SHIPPED", orderService.updateOrderStatus(1, OrderStatusRequest.builder().status("SHIPPED").build()).getStatus());
    }

    @Test
    void shouldAddTrackingInformation() {
        Order order = Order.builder()
                .orderId(1)
                .status("PLACED")
                .build();
        doReturn(Optional.of(order)).when(orderRepository).findById(1);

        OrderResponse response = orderService.addTrackingInfo(1, OrderTrackingRequest.builder()
                .carrier("FedEx")
                .trackingNumber("TRACK123")
                .build());

        assertEquals("SHIPPED", response.getStatus());
        assertEquals("TRACK123", response.getTrackingNumber());
    }
}
