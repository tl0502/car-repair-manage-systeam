package com.carrepair.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carrepair.common.ApiResponse;
import com.carrepair.dto.VehicleCreateRequest;
import com.carrepair.entity.Vehicle;
import com.carrepair.mapper.VehicleMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleMapper vehicleMapper;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR','TECHNICIAN')")
    public ApiResponse<List<Vehicle>> list() {
        return ApiResponse.ok(vehicleMapper.selectList(new QueryWrapper<Vehicle>().orderByDesc("created_at")));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR')")
    public ApiResponse<Vehicle> create(@RequestBody @Valid VehicleCreateRequest request) {
        Vehicle vehicle = new Vehicle();
        vehicle.setCustomerId(request.getCustomerId());
        vehicle.setPlateNo(request.getPlateNo());
        vehicle.setVin(request.getVin());
        vehicle.setBrand(request.getBrand());
        vehicle.setModel(request.getModel());
        vehicle.setManufactureYear(request.getManufactureYear());
        vehicle.setCreatedAt(LocalDateTime.now());
        vehicleMapper.insert(vehicle);
        return ApiResponse.ok(vehicle);
    }
}
