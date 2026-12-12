package com.company.ordersystem.service.impl;

import com.company.ordersystem.dto.request.CreateOrderRequest;
import com.company.ordersystem.dto.request.UpdateOrderStatusRequest;
import com.company.ordersystem.dto.response.OrderResponse;
import com.company.ordersystem.entity.Customer;
import com.company.ordersystem.entity.Order;
import com.company.ordersystem.enums.OrderStatus;
import com.company.ordersystem.exception.BusinessException;
import com.company.ordersystem.exception.ResourceNotFoundException;
import com.company.ordersystem.mapper.OrderMapper;
import com.company.ordersystem.repository.CustomerRepository;
import com.company.ordersystem.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Spy
    private OrderMapper orderMapper = new OrderMapper();

    @InjectMocks
    private OrderServiceImpl orderService;

    private Customer sampleCustomer;
    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        sampleCustomer = Customer.builder()
                .fullName("Hamza Alhafez")
                .email("hamza@example.com")
                .phone("+963999111222")
                .build();
        sampleCustomer.setId(1L);

        sampleOrder = Order.builder()
                .customer(sampleCustomer)
                .productName("Mechanical Keyboard")
                .quantity(2)
                .price(new BigDecimal("120.00"))
                .status(OrderStatus.PENDING)
                .build();
        sampleOrder.setId(10L);
        sampleOrder.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void createOrder_WhenCustomerExists_ReturnsCreatedOrderWithPendingStatus() {
        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(1L)
                .productName("Mechanical Keyboard")
                .quantity(2)
                .price(new BigDecimal("120.00"))
                .build();

        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order saved = invocation.getArgument(0);
            saved.setId(10L);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        OrderResponse response = orderService.createOrder(request);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals(1L, response.getCustomerId());
        assertEquals(OrderStatus.PENDING, response.getStatus());
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createOrder_WhenCustomerDoesNotExist_ThrowsResourceNotFoundException() {
        CreateOrderRequest request = CreateOrderRequest.builder()
                .customerId(99L)
                .productName("Monitor")
                .quantity(1)
                .price(new BigDecimal("300.00"))
                .build();

        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.createOrder(request));
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void getOrdersByCustomerId_WhenCustomerExists_ReturnsOrderList() {
        when(customerRepository.existsById(1L)).thenReturn(true);
        when(orderRepository.findByCustomerIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(sampleOrder));

        List<OrderResponse> responses = orderService.getOrdersByCustomerId(1L);

        assertEquals(1, responses.size());
        assertEquals("Mechanical Keyboard", responses.get(0).getProductName());
    }

    @Test
    void getOrdersByCustomerId_WhenCustomerDoesNotExist_ThrowsResourceNotFoundException() {
        when(customerRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrdersByCustomerId(99L));
        verify(orderRepository, never()).findByCustomerIdOrderByCreatedAtDesc(any());
    }

    @Test
    void updateOrderStatus_WhenOrderIsPending_UpdatesStatusSuccessfully() {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CONFIRMED);

        when(orderRepository.findById(10L)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.updateOrderStatus(10L, request);

        assertEquals(OrderStatus.CONFIRMED, response.getStatus());
        verify(orderRepository).save(sampleOrder);
    }

    @Test
    void updateOrderStatus_WhenOrderIsDelivered_ThrowsBusinessException() {
        sampleOrder.setStatus(OrderStatus.DELIVERED);
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest(OrderStatus.CANCELLED);

        when(orderRepository.findById(10L)).thenReturn(Optional.of(sampleOrder));

        assertThrows(BusinessException.class, () -> orderService.updateOrderStatus(10L, request));
        verify(orderRepository, never()).save(any(Order.class));
    }
}