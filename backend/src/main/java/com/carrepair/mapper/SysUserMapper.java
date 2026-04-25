package com.carrepair.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.carrepair.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("select * from sys_user where username = #{username} limit 1")
    SysUser selectByUsername(@Param("username") String username);

    @Select("select * from sys_user where role = #{role} and status = 1")
    List<SysUser> selectByRole(@Param("role") String role);
}
