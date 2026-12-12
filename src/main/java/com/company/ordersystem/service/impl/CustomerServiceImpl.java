package com.company.ordersystem.service.impl;

import com.company.ordersystem.dto.request.CreateCustomerRequest;
import com.company.ordersystem.dto.response.CustomerResponse;
import com.company.ordersystem.entity.Customer;
import com.company.ordersystem.exception.BusinessException;
import com.company.ordersystem.mapper.CustomerMapper;
import com.company.ordersystem.repository.CustomerRepository;
import com.company.ordersystem.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (customerRepository.existsByEmail(normalizedEmail)) {
            throw new BusinessException("Customer with email '" + normalizedEmail + "' already exists");
        }

        Customer customer = customerMapper.toEntity(request);
        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toResponse(savedCustomer);
    }
}