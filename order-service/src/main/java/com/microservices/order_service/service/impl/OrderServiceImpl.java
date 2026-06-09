package com.microservices.order_service.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import com.microservices.order_service.client.CartServiceClient;
import com.microservices.order_service.dto.request.CartCheckoutRequest;
import com.microservices.order_service.dto.request.OrderCheckoutRequest;
import com.microservices.order_service.dto.request.OrderFinalizeRequest;
import com.microservices.order_service.dto.request.OrderReturnRequest;
import com.microservices.order_service.dto.request.OrderStatusRequest;
import com.microservices.order_service.dto.request.OrderTrackingRequest;
import com.microservices.order_service.dto.response.CartResponse;
import com.microservices.order_service.dto.response.CartTotalsResponse;
import com.microservices.order_service.dto.response.OrderResponse;
import com.microservices.order_service.dto.response.OrderStatusResponse;
import com.microservices.order_service.dto.response.ReturnStatusResponse;
import com.microservices.order_service.entity.Order;
import com.microservices.order_service.entity.OrderItem;
import com.microservices.order_service.exception.wrapper.OrderNotFoundException;
import com.microservices.order_service.mapper.OrderMapper;
import com.microservices.order_service.repository.OrderRepository;
import com.microservices.order_service.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartServiceClient cartServiceClient;

    @Override
    @Transactional
    public OrderResponse checkout(final OrderCheckoutRequest request) {
        log.info("Checkout requested for cart {}", request.getCartId());
        CartResponse cart = cartServiceClient.fetchCart(request.getCartId());
        if (cart == null) {
            throw new OrderNotFoundException("Cart not found for id: " + request.getCartId());
        }
        if (!cart.getCustomerId().equals(request.getCustomerId())) {
            throw new IllegalArgumentException("Cart does not belong to customer: " + request.getCustomerId());
        }

        CartTotalsResponse totals = cartServiceClient.calculateCart(request.getCartId());

        Order order = Order.builder()
                .cartId(request.getCartId())
                .customerId(request.getCustomerId())
                .status("PENDING")
                .paymentMethod(request.getPaymentMethod())
                .shippingAddress(request.getShippingAddress())
                .shippingType(request.getShippingType())
                .subTotal(totals.getSubTotal())
                .taxAmount(totals.getTaxAmount())
                .deliveryCharge(totals.getDeliveryCharge())
                .discountValue(totals.getDiscountValue())
                .grandTotal(totals.getGrandTotal())
                .totalItems(cart.getItems() != null ? cart.getItems().stream().mapToInt(i -> i.getQuantity() == null ? 0 : i.getQuantity()).sum() : 0)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        if (cart.getItems() != null) {
            cart.getItems().forEach(item -> order.addItem(OrderItem.builder()
                    .productId(item.getProductId())
                    .sku(item.getSku())
                    .productName(item.getProductName())
                    .quantity(item.getQuantity())
                    .unitPrice(item.getUnitPrice())
                    .build()));
        }

        return OrderMapper.map(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse finalizeOrder(final OrderFinalizeRequest request) {
        log.info("Finalizing order {}", request.getOrderId());
        Order order = findOrder(request.getOrderId());
        if (!"PENDING".equals(order.getStatus())) {
            throw new IllegalStateException("Only pending orders can be finalized");
        }

        cartServiceClient.checkoutCart(order.getCartId(), CartCheckoutRequest.builder()
                .paymentMethod(request.getPaymentMethod())
                .deliveryType(order.getShippingType())
                .deliveryAddress(order.getShippingAddress())
                .build());

        order.setPaymentTransactionId(request.getPaymentTransactionId());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setStatus("PLACED");
        order.setUpdatedAt(Instant.now());
        return OrderMapper.map(orderRepository.save(order));
    }

    @Override
    public List<OrderResponse> listOrdersForCustomer(final String customerId) {
        return orderRepository.findByCustomerId(customerId).stream()
                .map(OrderMapper::map)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse getOrderById(final Integer orderId) {
        return OrderMapper.map(findOrder(orderId));
    }

    @Override
    public OrderStatusResponse getOrderStatus(final Integer orderId) {
        Order order = findOrder(orderId);
        return OrderStatusResponse.builder()
                .orderId(order.getOrderId())
                .status(order.getStatus())
                .build();
    }

    @Override
    @Transactional
    public OrderStatusResponse updateOrderStatus(final Integer orderId, final OrderStatusRequest request) {
        Order order = findOrder(orderId);
        order.setStatus(request.getStatus());
        order.setUpdatedAt(Instant.now());
        orderRepository.save(order);
        return OrderStatusResponse.builder()
                .orderId(order.getOrderId())
                .status(order.getStatus())
                .build();
    }

    @Override
    @Transactional
    public OrderResponse addTrackingInfo(final Integer orderId, final OrderTrackingRequest request) {
        Order order = findOrder(orderId);
        order.setCarrier(request.getCarrier());
        order.setTrackingNumber(request.getTrackingNumber());
        if (order.getStatus() == null || "PENDING".equals(order.getStatus())) {
            order.setStatus("SHIPPED");
        }
        order.setUpdatedAt(Instant.now());
        return OrderMapper.map(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(final Integer orderId) {
        Order order = findOrder(orderId);
        if ("DELIVERED".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            throw new IllegalStateException("Order cannot be cancelled in current state: " + order.getStatus());
        }
        order.setStatus("CANCELLED");
        order.setUpdatedAt(Instant.now());
        return OrderMapper.map(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse initiateReturn(final Integer orderId, final OrderReturnRequest request) {
        Order order = findOrder(orderId);
        if (!"DELIVERED".equals(order.getStatus()) && !"PLACED".equals(order.getStatus())) {
            throw new IllegalStateException("Return can only be initiated for placed or delivered orders");
        }
        order.setReturnStatus("REQUESTED");
        order.setReturnReason(request.getReason());
        order.setUpdatedAt(Instant.now());
        return OrderMapper.map(orderRepository.save(order));
    }

    @Override
    public ReturnStatusResponse getReturnStatus(final Integer orderId) {
        Order order = findOrder(orderId);
        return ReturnStatusResponse.builder()
                .orderId(order.getOrderId())
                .returnStatus(order.getReturnStatus())
                .returnReason(order.getReturnReason())
                .build();
    }

    private Order findOrder(final Integer orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
    }
}
