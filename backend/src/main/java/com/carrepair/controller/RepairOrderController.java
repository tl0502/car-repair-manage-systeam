package com.carrepair.controller;

import com.carrepair.common.ApiResponse;
import com.carrepair.dto.*;
import com.carrepair.entity.RepairOrder;
import com.carrepair.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class RepairOrderController {

    private final OrderService orderService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR','TECHNICIAN','CASHIER')")
    public ApiResponse<List<RepairOrder>> list() {
        return ApiResponse.ok(orderService.listOrders());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR')")
    public ApiResponse<RepairOrder> create(@RequestBody @Valid RepairOrderCreateRequest request) {
        return ApiResponse.ok(orderService.createOrder(request));
    }

    @PostMapping("/assign")
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR')")
    public ApiResponse<Void> assign(@RequestBody @Valid AssignmentRequest request) {
        orderService.assignTechnician(request);
        return ApiResponse.ok();
    }

    @PostMapping("/items")
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR','TECHNICIAN')")
    public ApiResponse<Void> addItem(@RequestBody @Valid RepairItemCreateRequest request) {
        orderService.addRepairItem(request);
        return ApiResponse.ok();
    }

    @PostMapping("/issue-part")
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR','TECHNICIAN')")
    public ApiResponse<Void> issuePart(@RequestBody @Valid MaterialIssueRequest request) {
        orderService.issueMaterial(request);
        return ApiResponse.ok();
    }

    @PostMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR','TECHNICIAN')")
    public ApiResponse<Void> updateStatus(@RequestBody @Valid StatusUpdateRequest request) {
        orderService.updateStatus(request);
        return ApiResponse.ok();
    }

    @PostMapping("/settle")
    @PreAuthorize("hasAnyRole('ADMIN','CASHIER')")
    public ApiResponse<Void> settle(@RequestBody @Valid SettleRequest request) {
        orderService.settle(request);
        return ApiResponse.ok();
    }

    @GetMapping("/settlement-view")
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR','CASHIER')")
    public ApiResponse<List<Map<String, Object>>> settlementView() {
        return ApiResponse.ok(orderService.settlementView());
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR','CASHIER','TECHNICIAN')")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.ok(orderService.dashboard());
    }
}
