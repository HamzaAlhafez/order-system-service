package com.company.ordersystem.mapper;

import com.company.ordersystem.dto.request.CreateOrderRequest;
import com.company.ordersystem.dto.response.OrderResponse;
import com.company.ordersystem.entity.Customer;
import com.company.ordersystem.entity.Order;
import com.company.ordersystem.enums.OrderStatus;
import org.springframework.stereotype.Component;


@Component
public class OrderMapper {
    public Order toEntity(CreateOrderRequest request, Customer customer) {
        return Order.builder()
                .customer(customer)
                .productName(request.getProductName().trim())
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .status(OrderStatus.PENDING)
                .build();
    }

    public OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerId(order.getCustomer().getId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .price(order.getPrice())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }
}
