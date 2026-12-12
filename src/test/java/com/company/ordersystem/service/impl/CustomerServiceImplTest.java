package com.company.ordersystem.service.impl;

import com.company.ordersystem.dto.request.CreateCustomerRequest;
import com.company.ordersystem.dto.response.CustomerResponse;
import com.company.ordersystem.entity.Customer;
import com.company.ordersystem.exception.BusinessException;
import com.company.ordersystem.mapper.CustomerMapper;
import com.company.ordersystem.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Spy
    private CustomerMapper customerMapper = new CustomerMapper();

    @InjectMocks
    private CustomerServiceImpl customerService;

    private CreateCustomerRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = CreateCustomerRequest.builder()
                .fullName("Hamza Alhafez")
                .email("Hamza@Example.com")
                .phone("+963999111222")
                .build();
    }

    @Test
    void createCustomer_WhenEmailIsUnique_ReturnsSavedCustomerResponse() {
        when(customerRepository.existsByEmail("hamza@example.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer saved = invocation.getArgument(0);
            saved.setId(1L);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        CustomerResponse response = customerService.createCustomer(validRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Hamza Alhafez", response.getFullName());
        assertEquals("hamza@example.com", response.getEmail());
        assertEquals("+963999111222", response.getPhone());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void createCustomer_WhenEmailAlreadyExists_ThrowsBusinessException() {
        when(customerRepository.existsByEmail("hamza@example.com")).thenReturn(true);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.createCustomer(validRequest)
        );

        assertEquals("Customer with email 'hamza@example.com' already exists", exception.getMessage());
        verify(customerRepository, never()).save(any(Customer.class));
    }
}