package com.carrepair.controller;

import com.carrepair.common.ApiResponse;
import com.carrepair.dto.CustomerCreateRequest;
import com.carrepair.dto.CustomerUpdateRequest;
import com.carrepair.entity.Customer;
import com.carrepair.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR')")
    public ApiResponse<List<Customer>> list() {
        return ApiResponse.ok(customerService.listCustomers());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR')")
    public ApiResponse<Customer> create(@RequestBody @Valid CustomerCreateRequest request) {
        return ApiResponse.ok(customerService.createCustomer(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR')")
    public ApiResponse<Customer> update(@PathVariable Long id, @RequestBody @Valid CustomerUpdateRequest request) {
        return ApiResponse.ok(customerService.updateCustomer(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ApiResponse.ok();
    }
}
