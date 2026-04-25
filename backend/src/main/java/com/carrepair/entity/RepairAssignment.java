package com.carrepair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repair_assignment")
public class RepairAssignment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long technicianId;
    private String status;
    private LocalDateTime assignedAt;
}
