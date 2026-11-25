package com.learning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.learning.common.PageResult;
import com.learning.entity.SysRole;
import com.learning.mapper.SysRoleMapper;
import com.learning.mapper.SysRoleMenuMapper;
import com.learning.mapper.SysMenuMapper;
import com.learning.service.SysRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色Service实现
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysMenuMapper menuMapper;

    @Override
    public List<SysRole> selectRolesByUserId(Long userId) {
        return roleMapper.selectRolesByUserId(userId);
    }

    @Override
    public PageResult<SysRole> selectRolePage(SysRole role, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = roleMapper.selectRoleList(role);
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), (long) pageNum, (long) pageSize, list);
    }

    @Override
    public List<SysRole> selectRoleList() {
        return roleMapper.selectRoleList(new SysRole());
    }

    @Override
    public SysRole selectRoleById(Long id) {
        SysRole role = getById(id);
        if (role != null) {
            role.setMenuIds(menuMapper.selectMenuIdsByRoleId(id));
        }
        return role;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertRole(SysRole role) {
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        role.setDelFlag(0);
        int rows = roleMapper.insert(role);
        
        // 关联菜单
        if (role.getMenuIds() != null && role.getMenuIds().size() > 0) {
            roleMenuMapper.batchInsert(role.getId(), role.getMenuIds().toArray(new Long[0]));
        }
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRole(SysRole role) {
        role.setUpdateTime(LocalDateTime.now());
        int rows = roleMapper.updateById(role);
        
        // 更新菜单关联
        if (role.getMenuIds() != null) {
            roleMenuMapper.deleteByRoleId(role.getId());
            if (role.getMenuIds().size() > 0) {
                roleMenuMapper.batchInsert(role.getId(), role.getMenuIds().toArray(new Long[0]));
            }
        }
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRole(Long id) {
        roleMenuMapper.deleteByRoleId(id);
        return removeById(id);
    }
}








