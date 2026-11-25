package com.learning.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.learning.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户Mapper
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户（包含角色）
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 查询用户列表（包含角色）
     */
    List<SysUser> selectUserList(@Param("user") SysUser user);

    /**
     * 根据ID查询用户（包含角色）
     */
    SysUser selectUserById(@Param("id") Long id);
}








