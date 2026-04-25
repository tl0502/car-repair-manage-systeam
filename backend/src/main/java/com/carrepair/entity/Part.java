package com.carrepair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("part")
public class Part {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String partCode;
    private String partName;
    private BigDecimal unitPrice;
    private Integer stockQty;
    private Integer minStock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
