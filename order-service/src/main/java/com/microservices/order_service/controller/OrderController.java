package com.microservices.order_service.controller;

import java.util.List;

import com.microservices.order_service.dto.request.OrderCheckoutRequest;
import com.microservices.order_service.dto.request.OrderFinalizeRequest;
import com.microservices.order_service.dto.request.OrderReturnRequest;
import com.microservices.order_service.dto.request.OrderStatusRequest;
import com.microservices.order_service.dto.request.OrderTrackingRequest;
import com.microservices.order_service.dto.response.OrderResponse;
import com.microservices.order_service.dto.response.OrderStatusResponse;
import com.microservices.order_service.dto.response.ReturnStatusResponse;
import com.microservices.order_service.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(@Valid @RequestBody final OrderCheckoutRequest request) {
        log.info("Initiating checkout for cart {}", request.getCartId());
        return ResponseEntity.ok(orderService.checkout(request));
    }

    @PostMapping
    public ResponseEntity<OrderResponse> finalizeOrder(@Valid @RequestBody final OrderFinalizeRequest request) {
        log.info("Finalizing order {}", request.getOrderId());
        return ResponseEntity.ok(orderService.finalizeOrder(request));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> listCustomerOrders(@RequestParam("customerId") @NotBlank final String customerId) {
        log.info("Listing orders for customer {}", customerId);
        return ResponseEntity.ok(orderService.listOrdersForCustomer(customerId));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrder(@PathVariable("orderId") final Integer orderId) {
        log.info("Fetching order details {}", orderId);
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    @GetMapping("/{orderId}/status")
    public ResponseEntity<OrderStatusResponse> getOrderStatus(@PathVariable("orderId") final Integer orderId) {
        log.info("Fetching order status {}", orderId);
        return ResponseEntity.ok(orderService.getOrderStatus(orderId));
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderStatusResponse> updateOrderStatus(@PathVariable("orderId") final Integer orderId,
                                                                 @Valid @RequestBody final OrderStatusRequest request) {
        log.info("Updating order status {} to {}", orderId, request.getStatus());
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, request));
    }

    @PutMapping("/{orderId}/tracking")
    public ResponseEntity<OrderResponse> addTrackingInfo(@PathVariable("orderId") final Integer orderId,
                                                         @Valid @RequestBody final OrderTrackingRequest request) {
        log.info("Adding tracking info to order {}", orderId);
        return ResponseEntity.ok(orderService.addTrackingInfo(orderId, request));
    }

    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@PathVariable("orderId") final Integer orderId) {
        log.info("Cancelling order {}", orderId);
        return ResponseEntity.ok(orderService.cancelOrder(orderId));
    }

    @PostMapping("/{orderId}/returns")
    public ResponseEntity<OrderResponse> initiateReturn(@PathVariable("orderId") final Integer orderId,
                                                        @Valid @RequestBody final OrderReturnRequest request) {
        log.info("Initiating return for order {}", orderId);
        return ResponseEntity.ok(orderService.initiateReturn(orderId, request));
    }

    @GetMapping("/{orderId}/returns")
    public ResponseEntity<ReturnStatusResponse> getReturnStatus(@PathVariable("orderId") final Integer orderId) {
        log.info("Fetching return status for order {}", orderId);
        return ResponseEntity.ok(orderService.getReturnStatus(orderId));
    }
}
