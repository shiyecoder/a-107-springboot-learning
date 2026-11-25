package com.learning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.learning.entity.SysMenu;
import com.learning.mapper.SysMenuMapper;
import com.learning.service.SysMenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单Service实现
 */
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    private final SysMenuMapper menuMapper;

    @Override
    public List<SysMenu> selectMenusByUserId(Long userId) {
        return menuMapper.selectMenusByUserId(userId);
    }

    @Override
    public List<SysMenu> selectMenuTreeByUserId(Long userId) {
        List<SysMenu> menus = menuMapper.selectMenusByUserId(userId);
        return buildMenuTree(menus);
    }

    @Override
    public List<Long> selectMenuIdsByRoleId(Long roleId) {
        return menuMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    public List<SysMenu> selectMenuList(SysMenu menu) {
        return menuMapper.selectMenuList(menu);
    }

    @Override
    public List<SysMenu> selectMenuTree() {
        List<SysMenu> menus = menuMapper.selectMenuList(new SysMenu());
        return buildMenuTree(menus);
    }

    @Override
    public List<String> selectPermsByUserId(Long userId) {
        return menuMapper.selectPermsByUserId(userId);
    }

    @Override
    public boolean insertMenu(SysMenu menu) {
        menu.setCreateTime(LocalDateTime.now());
        menu.setUpdateTime(LocalDateTime.now());
        menu.setDelFlag(0);
        return save(menu);
    }

    @Override
    public boolean updateMenu(SysMenu menu) {
        menu.setUpdateTime(LocalDateTime.now());
        return updateById(menu);
    }

    @Override
    public boolean deleteMenu(Long id) {
        return removeById(id);
    }

    /**
     * 构建菜单树
     */
    private List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        List<SysMenu> tree = new ArrayList<>();
        List<Long> menuIds = menus.stream().map(SysMenu::getId).collect(Collectors.toList());
        
        for (SysMenu menu : menus) {
            // 找到根节点
            if (!menuIds.contains(menu.getParentId())) {
                buildChildren(menu, menus);
                tree.add(menu);
            }
        }
        
        // 如果没有根节点，说明所有节点都是根节点
        if (tree.isEmpty()) {
            tree = menus.stream()
                    .filter(m -> m.getParentId() == 0L)
                    .peek(m -> buildChildren(m, menus))
                    .collect(Collectors.toList());
        }
        return tree;
    }

    /**
     * 递归构建子菜单
     */
    private void buildChildren(SysMenu parent, List<SysMenu> menus) {
        List<SysMenu> children = menus.stream()
                .filter(m -> m.getParentId().equals(parent.getId()))
                .peek(m -> buildChildren(m, menus))
                .collect(Collectors.toList());
        parent.setChildren(children);
    }
}








