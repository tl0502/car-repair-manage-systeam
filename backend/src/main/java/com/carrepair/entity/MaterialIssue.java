package com.carrepair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("material_issue")
public class MaterialIssue {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long partId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private Long operatorId;
    private LocalDateTime issuedAt;
}
