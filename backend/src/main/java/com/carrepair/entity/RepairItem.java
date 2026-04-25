package com.carrepair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("repair_item")
public class RepairItem {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String itemName;
    private BigDecimal laborHours;
    private BigDecimal laborFee;
    private String remark;
}
