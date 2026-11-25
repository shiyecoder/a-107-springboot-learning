package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.entity.SysMenu;

import java.util.List;

/**
 * 菜单Service接口
 */
public interface SysMenuService extends IService<SysMenu> {

    /**
     * 根据用户ID查询菜单列表
     */
    List<SysMenu> selectMenusByUserId(Long userId);

    /**
     * 根据用户ID查询菜单树
     */
    List<SysMenu> selectMenuTreeByUserId(Long userId);

    /**
     * 根据角色ID查询菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(Long roleId);

    /**
     * 查询所有菜单列表
     */
    List<SysMenu> selectMenuList(SysMenu menu);

    /**
     * 查询菜单树
     */
    List<SysMenu> selectMenuTree();

    /**
     * 根据用户ID查询权限标识列表
     */
    List<String> selectPermsByUserId(Long userId);

    /**
     * 新增菜单
     */
    boolean insertMenu(SysMenu menu);

    /**
     * 修改菜单
     */
    boolean updateMenu(SysMenu menu);

    /**
     * 删除菜单
     */
    boolean deleteMenu(Long id);
}








