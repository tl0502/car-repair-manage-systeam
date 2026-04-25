package com.carrepair.service;

import com.carrepair.dto.*;
import com.carrepair.entity.RepairOrder;

import java.util.List;
import java.util.Map;

public interface OrderService {

    RepairOrder createOrder(RepairOrderCreateRequest request);

    void assignTechnician(AssignmentRequest request);

    void addRepairItem(RepairItemCreateRequest request);

    void issueMaterial(MaterialIssueRequest request);

    void updateStatus(StatusUpdateRequest request);

    void settle(SettleRequest request);

    List<RepairOrder> listOrders();

    List<Map<String, Object>> settlementView();

    Map<String, Object> dashboard();
}
