package com.microservices.order_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microservices.order_service.dto.request.OrderCheckoutRequest;
import com.microservices.order_service.dto.request.OrderFinalizeRequest;
import com.microservices.order_service.dto.request.OrderReturnRequest;
import com.microservices.order_service.dto.request.OrderStatusRequest;
import com.microservices.order_service.dto.request.OrderTrackingRequest;
import com.microservices.order_service.dto.response.OrderResponse;
import com.microservices.order_service.dto.response.OrderStatusResponse;
import com.microservices.order_service.dto.response.ReturnStatusResponse;
import com.microservices.order_service.service.OrderService;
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

@WebMvcTest(OrderController.class)
class OrderControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @Test
    void shouldCheckoutOrder() throws Exception {
        OrderCheckoutRequest request = OrderCheckoutRequest.builder()
                .cartId(100)
                .customerId("CUST1001")
                .shippingAddress("123 Test St")
                .shippingType("STANDARD")
                .paymentMethod("UPI")
                .build();

        OrderResponse response = OrderResponse.builder()
                .orderId(1)
                .customerId("CUST1001")
                .status("PENDING")
                .grandTotal(316.0)
                .build();

        Mockito.when(orderService.checkout(any(OrderCheckoutRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/orders/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.orderId").value(1));
    }

    @Test
    void shouldFinalizeOrder() throws Exception {
        OrderFinalizeRequest request = OrderFinalizeRequest.builder()
                .orderId(1)
                .paymentMethod("UPI")
                .paymentTransactionId("TXN100")
                .build();

        OrderResponse response = OrderResponse.builder()
                .orderId(1)
                .status("PLACED")
                .paymentTransactionId("TXN100")
                .build();

        Mockito.when(orderService.finalizeOrder(any(OrderFinalizeRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.paymentTransactionId").value("TXN100"));
    }

    @Test
    void shouldReturnOrderStatus() throws Exception {
        OrderStatusResponse response = OrderStatusResponse.builder()
                .orderId(1)
                .status("SHIPPED")
                .build();

        Mockito.when(orderService.getOrderStatus(eq(1))).thenReturn(response);

        mockMvc.perform(get("/api/v1/orders/1/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));
    }

    @Test
    void shouldAddTrackingInfo() throws Exception {
        OrderTrackingRequest request = OrderTrackingRequest.builder()
                .carrier("FedEx")
                .trackingNumber("TRACK123")
                .build();

        OrderResponse response = OrderResponse.builder()
                .orderId(1)
                .status("SHIPPED")
                .trackingNumber("TRACK123")
                .carrier("FedEx")
                .build();

        Mockito.when(orderService.addTrackingInfo(eq(1), any(OrderTrackingRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/orders/1/tracking")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trackingNumber").value("TRACK123"));
    }

    @Test
    void shouldCancelOrder() throws Exception {
        OrderResponse response = OrderResponse.builder()
                .orderId(1)
                .status("CANCELLED")
                .build();

        Mockito.when(orderService.cancelOrder(eq(1))).thenReturn(response);

        mockMvc.perform(post("/api/v1/orders/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void shouldInitiateReturn() throws Exception {
        OrderReturnRequest request = OrderReturnRequest.builder()
                .reason("Defective item")
                .build();

        OrderResponse response = OrderResponse.builder()
                .orderId(1)
                .status("PLACED")
                .returnStatus("REQUESTED")
                .returnReason("Defective item")
                .build();

        Mockito.when(orderService.initiateReturn(eq(1), any(OrderReturnRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/orders/1/returns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnStatus").value("REQUESTED"));
    }

    @Test
    void shouldGetReturnStatus() throws Exception {
        ReturnStatusResponse response = ReturnStatusResponse.builder()
                .orderId(1)
                .returnStatus("REQUESTED")
                .returnReason("Defective item")
                .build();

        Mockito.when(orderService.getReturnStatus(eq(1))).thenReturn(response);

        mockMvc.perform(get("/api/v1/orders/1/returns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnStatus").value("REQUESTED"));
    }
}
