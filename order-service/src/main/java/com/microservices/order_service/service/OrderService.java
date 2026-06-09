package com.microservices.order_service.service;

import java.util.List;

import com.microservices.order_service.dto.request.OrderCheckoutRequest;
import com.microservices.order_service.dto.request.OrderFinalizeRequest;
import com.microservices.order_service.dto.request.OrderReturnRequest;
import com.microservices.order_service.dto.request.OrderStatusRequest;
import com.microservices.order_service.dto.request.OrderTrackingRequest;
import com.microservices.order_service.dto.response.OrderResponse;
import com.microservices.order_service.dto.response.OrderStatusResponse;
import com.microservices.order_service.dto.response.ReturnStatusResponse;

public interface OrderService {
    OrderResponse checkout(final OrderCheckoutRequest request);
    OrderResponse finalizeOrder(final OrderFinalizeRequest request);
    List<OrderResponse> listOrdersForCustomer(final String customerId);
    OrderResponse getOrderById(final Integer orderId);
    OrderStatusResponse getOrderStatus(final Integer orderId);
    OrderStatusResponse updateOrderStatus(final Integer orderId, final OrderStatusRequest request);
    OrderResponse addTrackingInfo(final Integer orderId, final OrderTrackingRequest request);
    OrderResponse cancelOrder(final Integer orderId);
    OrderResponse initiateReturn(final Integer orderId, final OrderReturnRequest request);
    ReturnStatusResponse getReturnStatus(final Integer orderId);
}
