package com.microservices.order_service.mapper;

import com.microservices.order_service.dto.response.OrderItemResponse;
import com.microservices.order_service.dto.response.OrderResponse;
import com.microservices.order_service.entity.Order;
import com.microservices.order_service.entity.OrderItem;

import java.util.List;
import java.util.stream.Collectors;

public interface OrderMapper {

    static OrderResponse map(final Order order) {
        if (order == null) {
            return null;
        }

        return OrderResponse.builder()
                .orderId(order.getOrderId())
                .cartId(order.getCartId())
                .customerId(order.getCustomerId())
                .status(order.getStatus())
                .paymentMethod(order.getPaymentMethod())
                .paymentTransactionId(order.getPaymentTransactionId())
                .shippingAddress(order.getShippingAddress())
                .shippingType(order.getShippingType())
                .subTotal(order.getSubTotal())
                .taxAmount(order.getTaxAmount())
                .deliveryCharge(order.getDeliveryCharge())
                .discountValue(order.getDiscountValue())
                .grandTotal(order.getGrandTotal())
                .totalItems(order.getTotalItems())
                .trackingNumber(order.getTrackingNumber())
                .carrier(order.getCarrier())
                .returnStatus(order.getReturnStatus())
                .returnReason(order.getReturnReason())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .items(mapItems(order.getItems()))
                .build();
    }

    static List<OrderItemResponse> mapItems(final java.util.Set<OrderItem> items) {
        if (items == null) {
            return null;
        }
        return items.stream()
                .map(OrderMapper::mapItem)
                .collect(Collectors.toList());
    }

    static OrderItemResponse mapItem(final OrderItem item) {
        if (item == null) {
            return null;
        }
        return OrderItemResponse.builder()
                .itemId(item.getItemId())
                .productId(item.getProductId())
                .sku(item.getSku())
                .productName(item.getProductName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .build();
    }
}
