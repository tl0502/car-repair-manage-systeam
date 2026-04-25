package com.carrepair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repair_order")
public class RepairOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long vehicleId;
    private String symptom;
    private String status;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
    private Long adviserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
