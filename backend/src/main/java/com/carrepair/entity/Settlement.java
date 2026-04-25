package com.carrepair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("settlement")
public class Settlement {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private BigDecimal laborTotal;
    private BigDecimal partTotal;
    private BigDecimal totalAmount;
    private Long settledBy;
    private String paymentMethod;
    private LocalDateTime settledAt;
}
