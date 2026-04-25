package com.carrepair.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.carrepair.common.ApiResponse;
import com.carrepair.common.BizException;
import com.carrepair.dto.PartCreateRequest;
import com.carrepair.dto.StockAdjustRequest;
import com.carrepair.entity.Part;
import com.carrepair.mapper.PartMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/parts")
@RequiredArgsConstructor
public class PartController {

    private final PartMapper partMapper;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR','TECHNICIAN','CASHIER')")
    public ApiResponse<List<Part>> list() {
        return ApiResponse.ok(partMapper.selectList(new QueryWrapper<Part>().orderByAsc("part_code")));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR')")
    public ApiResponse<Part> create(@RequestBody @Valid PartCreateRequest request) {
        Part part = new Part();
        part.setPartCode(request.getPartCode());
        part.setPartName(request.getPartName());
        part.setUnitPrice(request.getUnitPrice());
        part.setStockQty(request.getStockQty());
        part.setMinStock(request.getMinStock());
        part.setCreatedAt(LocalDateTime.now());
        part.setUpdatedAt(LocalDateTime.now());
        partMapper.insert(part);
        return ApiResponse.ok(part);
    }

    @PostMapping("/increase-stock")
    @PreAuthorize("hasAnyRole('ADMIN','SERVICE_ADVISOR')")
    public ApiResponse<Void> increaseStock(@RequestBody @Valid StockAdjustRequest request) {
        Part part = partMapper.selectById(request.getPartId());
        if (part == null) {
            throw new BizException("part not found");
        }
        part.setStockQty(part.getStockQty() + request.getDelta());
        part.setUpdatedAt(LocalDateTime.now());
        partMapper.updateById(part);
        return ApiResponse.ok();
    }
}
