package com.carrepair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.carrepair.entity.RepairOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface RepairOrderMapper extends BaseMapper<RepairOrder> {

    @Update("call sp_generate_settlement(#{orderId}, #{operatorId}, #{paymentMethod})")
    void callGenerateSettlement(@Param("orderId") Long orderId,
                                @Param("operatorId") Long operatorId,
                                @Param("paymentMethod") String paymentMethod);

    @Select("select * from v_order_settlement order by created_at desc")
    List<Map<String, Object>> selectSettlementView();

    @Select("""
        select v.*
        from v_order_settlement v
        join repair_assignment ra on ra.order_id = v.order_id
        where ra.technician_id = #{technicianId}
        order by v.created_at desc
        """)
    List<Map<String, Object>> selectSettlementViewByTechnicianId(@Param("technicianId") Long technicianId);

    @Select("select status, count(*) as total from repair_order group by status")
    List<Map<String, Object>> selectStatusStats();

    @Select("""
        select o.status, count(distinct o.id) as total
        from repair_order o
        join repair_assignment ra on ra.order_id = o.id
        where ra.technician_id = #{technicianId}
        group by o.status
        """)
    List<Map<String, Object>> selectStatusStatsByTechnicianId(@Param("technicianId") Long technicianId);

    @Select("select count(*) from repair_order where date(created_at) = curdate()")
    Integer selectTodayOrderCount();

    @Select("""
        select count(distinct o.id)
        from repair_order o
        join repair_assignment ra on ra.order_id = o.id
        where ra.technician_id = #{technicianId}
          and date(o.created_at) = curdate()
        """)
    Integer selectTodayOrderCountByTechnicianId(@Param("technicianId") Long technicianId);

    @Select("""
        select distinct o.*
        from repair_order o
        join repair_assignment ra on ra.order_id = o.id
        where ra.technician_id = #{technicianId}
        order by o.created_at desc
        """)
    List<RepairOrder> selectOrdersByTechnicianId(@Param("technicianId") Long technicianId);

    @Select("select count(1) from repair_assignment where order_id = #{orderId} and technician_id = #{technicianId}")
    Integer countTechnicianAssignment(@Param("orderId") Long orderId, @Param("technicianId") Long technicianId);

    @Update("update repair_order set status = #{status}, updated_at = now() where id = #{orderId}")
    int updateStatus(@Param("orderId") Long orderId, @Param("status") String status);
}
