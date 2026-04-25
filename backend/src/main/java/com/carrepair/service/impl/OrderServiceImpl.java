package com.carrepair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carrepair.common.BizException;
import com.carrepair.dto.*;
import com.carrepair.entity.*;
import com.carrepair.mapper.*;
import com.carrepair.service.OperationLogService;
import com.carrepair.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final RepairOrderMapper repairOrderMapper;
    private final RepairAssignmentMapper repairAssignmentMapper;
    private final RepairItemMapper repairItemMapper;
    private final MaterialIssueMapper materialIssueMapper;
    private final PartMapper partMapper;
    private final SysUserMapper sysUserMapper;
    private final OperationLogService operationLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RepairOrder createOrder(RepairOrderCreateRequest request) {
        RepairOrder order = new RepairOrder();
        order.setOrderNo(generateOrderNo());
        order.setVehicleId(request.getVehicleId());
        order.setSymptom(request.getSymptom());
        order.setStatus(OrderStatus.WAITING_RECEIVE);
        order.setEstimatedDelivery(request.getEstimatedDelivery());
        order.setAdviserId(request.getAdviserId());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        repairOrderMapper.insert(order);

        operationLogService.log(order.getId(), request.getAdviserId(), "CREATE_ORDER", "create repair order");
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignTechnician(AssignmentRequest request) {
        RepairOrder order = requireOrder(request.getOrderId());
        if (OrderStatus.COMPLETED.equals(order.getStatus())) {
            throw new BizException("completed order cannot be reassigned");
        }

        RepairAssignment assignment = new RepairAssignment();
        assignment.setOrderId(request.getOrderId());
        assignment.setTechnicianId(request.getTechnicianId());
        assignment.setStatus("ASSIGNED");
        assignment.setAssignedAt(LocalDateTime.now());
        repairAssignmentMapper.insert(assignment);

        repairOrderMapper.updateStatus(request.getOrderId(), OrderStatus.REPAIRING);
        operationLogService.log(request.getOrderId(), request.getTechnicianId(), "ASSIGN_TECHNICIAN", "assign technician to order");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRepairItem(RepairItemCreateRequest request) {
        requireOrder(request.getOrderId());
        ensureTechnicianCanAccessOrder(request.getOrderId());

        RepairItem item = new RepairItem();
        item.setOrderId(request.getOrderId());
        item.setItemName(request.getItemName());
        item.setLaborHours(request.getLaborHours());
        item.setLaborFee(request.getLaborFee());
        item.setRemark(request.getRemark());
        repairItemMapper.insert(item);

        operationLogService.log(request.getOrderId(), null, "ADD_REPAIR_ITEM", "add repair item");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void issueMaterial(MaterialIssueRequest request) {
        requireOrder(request.getOrderId());
        ensureTechnicianCanAccessOrder(request.getOrderId());
        Part part = partMapper.selectById(request.getPartId());
        if (part == null) {
            throw new BizException("part not found");
        }
        if (part.getStockQty() < request.getQuantity()) {
            throw new BizException("insufficient stock");
        }

        MaterialIssue issue = new MaterialIssue();
        issue.setOrderId(request.getOrderId());
        issue.setPartId(request.getPartId());
        issue.setQuantity(request.getQuantity());
        issue.setOperatorId(request.getOperatorId());
        issue.setIssuedAt(LocalDateTime.now());
        materialIssueMapper.insert(issue);

        operationLogService.log(request.getOrderId(), request.getOperatorId(), "ISSUE_PART", "issue part: " + request.getPartId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(StatusUpdateRequest request) {
        RepairOrder order = requireOrder(request.getOrderId());
        ensureTechnicianCanAccessOrder(request.getOrderId());
        if (OrderStatus.COMPLETED.equals(order.getStatus())) {
            throw new BizException("completed order status cannot change");
        }

        if (!(OrderStatus.WAITING_RECEIVE.equals(request.getStatus())
            || OrderStatus.REPAIRING.equals(request.getStatus())
            || OrderStatus.PENDING_SETTLEMENT.equals(request.getStatus())
            || OrderStatus.COMPLETED.equals(request.getStatus()))) {
            throw new BizException("invalid order status");
        }

        repairOrderMapper.updateStatus(request.getOrderId(), request.getStatus());
        operationLogService.log(request.getOrderId(), null, "UPDATE_STATUS", "order status -> " + request.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void settle(SettleRequest request) {
        RepairOrder order = requireOrder(request.getOrderId());
        if (OrderStatus.COMPLETED.equals(order.getStatus())) {
            throw new BizException("order already settled");
        }
        repairOrderMapper.callGenerateSettlement(request.getOrderId(), request.getOperatorId(), request.getPaymentMethod());
        operationLogService.log(request.getOrderId(), request.getOperatorId(), "SETTLE_ORDER", "settle order");
    }

    @Override
    public List<RepairOrder> listOrders() {
        SysUser currentUser = currentUser();
        if (isTechnician(currentUser)) {
            return repairOrderMapper.selectOrdersByTechnicianId(currentUser.getId());
        }
        return repairOrderMapper.selectList(new QueryWrapper<RepairOrder>().orderByDesc("created_at"));
    }

    @Override
    public List<Map<String, Object>> settlementView() {
        SysUser currentUser = currentUser();
        if (isTechnician(currentUser)) {
            throw new AccessDeniedException("access denied");
        }
        return repairOrderMapper.selectSettlementView();
    }

    @Override
    public Map<String, Object> dashboard() {
        SysUser currentUser = currentUser();
        Map<String, Object> result = new HashMap<>();
        if (isTechnician(currentUser)) {
            result.put("todayOrders", repairOrderMapper.selectTodayOrderCountByTechnicianId(currentUser.getId()));
            result.put("statusStats", repairOrderMapper.selectStatusStatsByTechnicianId(currentUser.getId()));
            result.put("settlementRows", List.of());
            return result;
        }

        result.put("todayOrders", repairOrderMapper.selectTodayOrderCount());
        result.put("statusStats", repairOrderMapper.selectStatusStats());
        result.put("settlementRows", repairOrderMapper.selectSettlementView());
        return result;
    }

    private RepairOrder requireOrder(Long orderId) {
        RepairOrder order = repairOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("repair order not found");
        }
        return order;
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        return "RO" + date + UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase();
    }

    private SysUser currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BizException("unauthorized");
        }

        String username = String.valueOf(authentication.getPrincipal());
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null || user.getStatus() != 1) {
            throw new BizException("user not found or disabled");
        }
        return user;
    }

    private boolean isTechnician(SysUser user) {
        return "TECHNICIAN".equals(user.getRole());
    }

    private void ensureTechnicianCanAccessOrder(Long orderId) {
        SysUser user = currentUser();
        if (!isTechnician(user)) {
            return;
        }

        Integer count = repairOrderMapper.countTechnicianAssignment(orderId, user.getId());
        if (count == null || count <= 0) {
            throw new BizException("no permission for this order");
        }
    }
}
