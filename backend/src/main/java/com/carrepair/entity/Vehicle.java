package com.carrepair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("vehicle")
public class Vehicle {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long customerId;
    private String plateNo;
    private String vin;
    private String brand;
    private String model;
    private Integer manufactureYear;
    private LocalDateTime createdAt;
}
