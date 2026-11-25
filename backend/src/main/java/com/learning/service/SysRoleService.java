package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.SysRole;

import java.util.List;

/**
 * 角色Service接口
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 根据用户ID查询角色列表
     */
    List<SysRole> selectRolesByUserId(Long userId);

    /**
     * 分页查询角色列表
     */
    PageResult<SysRole> selectRolePage(SysRole role, Integer pageNum, Integer pageSize);

    /**
     * 查询所有角色列表
     */
    List<SysRole> selectRoleList();

    /**
     * 根据ID查询角色详情
     */
    SysRole selectRoleById(Long id);

    /**
     * 新增角色
     */
    boolean insertRole(SysRole role);

    /**
     * 修改角色
     */
    boolean updateRole(SysRole role);

    /**
     * 删除角色
     */
    boolean deleteRole(Long id);
}








