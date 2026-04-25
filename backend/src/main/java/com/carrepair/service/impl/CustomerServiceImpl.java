package com.carrepair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.carrepair.common.BizException;
import com.carrepair.dto.CustomerCreateRequest;
import com.carrepair.dto.CustomerUpdateRequest;
import com.carrepair.entity.*;
import com.carrepair.mapper.*;
import com.carrepair.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerMapper customerMapper;
    private final VehicleMapper vehicleMapper;
    private final RepairOrderMapper repairOrderMapper;
    private final RepairItemMapper repairItemMapper;
    private final MaterialIssueMapper materialIssueMapper;
    private final RepairAssignmentMapper repairAssignmentMapper;
    private final SettlementMapper settlementMapper;
    private final OperationLogMapper operationLogMapper;

    @Override
    public List<Customer> listCustomers() {
        return customerMapper.selectList(new LambdaQueryWrapper<Customer>().orderByDesc(Customer::getCreatedAt));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Customer createCustomer(CustomerCreateRequest request) {
        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setCreatedAt(LocalDateTime.now());
        customerMapper.insert(customer);
        return customer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Customer updateCustomer(Long id, CustomerUpdateRequest request) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BizException("customer not found");
        }

        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customerMapper.updateById(customer);
        return customer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCustomer(Long id) {
        Customer customer = customerMapper.selectById(id);
        if (customer == null) {
            throw new BizException("customer not found");
        }

        List<Vehicle> vehicles = vehicleMapper.selectList(
            new LambdaQueryWrapper<Vehicle>().eq(Vehicle::getCustomerId, id)
        );

        if (!vehicles.isEmpty()) {
            List<Long> vehicleIds = vehicles.stream().map(Vehicle::getId).toList();

            List<RepairOrder> orders = repairOrderMapper.selectList(
                new LambdaQueryWrapper<RepairOrder>().in(RepairOrder::getVehicleId, vehicleIds)
            );

            if (!orders.isEmpty()) {
                List<Long> orderIds = orders.stream().map(RepairOrder::getId).toList();

                repairItemMapper.delete(new LambdaQueryWrapper<RepairItem>().in(RepairItem::getOrderId, orderIds));
                materialIssueMapper.delete(new LambdaQueryWrapper<MaterialIssue>().in(MaterialIssue::getOrderId, orderIds));
                repairAssignmentMapper.delete(new LambdaQueryWrapper<RepairAssignment>().in(RepairAssignment::getOrderId, orderIds));
                settlementMapper.delete(new LambdaQueryWrapper<Settlement>().in(Settlement::getOrderId, orderIds));
                operationLogMapper.delete(new LambdaQueryWrapper<OperationLog>().in(OperationLog::getOrderId, orderIds));
                repairOrderMapper.delete(new LambdaQueryWrapper<RepairOrder>().in(RepairOrder::getId, orderIds));
            }

            vehicleMapper.delete(new LambdaQueryWrapper<Vehicle>().in(Vehicle::getId, vehicleIds));
        }

        customerMapper.deleteById(id);
    }
}
