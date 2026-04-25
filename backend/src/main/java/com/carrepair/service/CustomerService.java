package com.carrepair.service;

import com.carrepair.dto.CustomerCreateRequest;
import com.carrepair.dto.CustomerUpdateRequest;
import com.carrepair.entity.Customer;

import java.util.List;

public interface CustomerService {

    List<Customer> listCustomers();

    Customer createCustomer(CustomerCreateRequest request);

    Customer updateCustomer(Long id, CustomerUpdateRequest request);

    void deleteCustomer(Long id);
}
