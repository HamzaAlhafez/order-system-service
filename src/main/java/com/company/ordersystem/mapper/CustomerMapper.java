package com.company.ordersystem.mapper;

import com.company.ordersystem.dto.request.CreateCustomerRequest;
import com.company.ordersystem.dto.response.CustomerResponse;
import com.company.ordersystem.entity.Customer;
import org.springframework.stereotype.Component;


@Component

public class CustomerMapper {
    public Customer toEntity(CreateCustomerRequest request) {
        return Customer.builder()
                .fullName(request.getFullName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone().trim())
                .build();
    }

    public CustomerResponse toResponse(Customer customer) {
        return CustomerResponse.builder()
                .id(customer.getId())
                .fullName(customer.getFullName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .createdAt(customer.getCreatedAt())
                .build();
    }
}
