package com.company.ordersystem.service;

import com.company.ordersystem.dto.request.CreateCustomerRequest;
import com.company.ordersystem.dto.response.CustomerResponse;

public interface CustomerService {
    CustomerResponse createCustomer(CreateCustomerRequest request);
}
