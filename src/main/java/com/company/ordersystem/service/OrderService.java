package com.company.ordersystem.service;

import com.company.ordersystem.dto.request.CreateOrderRequest;
import com.company.ordersystem.dto.request.UpdateOrderStatusRequest;
import com.company.ordersystem.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {
    OrderResponse createOrder(CreateOrderRequest request);

    List<OrderResponse> getOrdersByCustomerId(Long customerId);

    OrderResponse updateOrderStatus(Long orderId, UpdateOrderStatusRequest request);
}
