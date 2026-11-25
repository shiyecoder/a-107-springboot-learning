package com.learning.controller;

import com.learning.common.Result;
import com.learning.entity.SysMenu;
import com.learning.service.SysMenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "菜单管理")
@RestController
@RequestMapping("/system/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService menuService;

    @ApiOperation("查询菜单列表")
    @GetMapping("/list")
    public Result<List<SysMenu>> list(SysMenu menu) {
        return Result.success(menuService.selectMenuList(menu));
    }

    @ApiOperation("获取菜单树")
    @GetMapping("/tree")
    public Result<List<SysMenu>> tree() {
        return Result.success(menuService.selectMenuTree());
    }

    @ApiOperation("获取角色菜单ID列表")
    @GetMapping("/roleMenuIds/{roleId}")
    public Result<List<Long>> getRoleMenuIds(@PathVariable Long roleId) {
        return Result.success(menuService.selectMenuIdsByRoleId(roleId));
    }

    @ApiOperation("获取菜单详情")
    @GetMapping("/{id}")
    public Result<SysMenu> getInfo(@PathVariable Long id) {
        return Result.success(menuService.getById(id));
    }

    @ApiOperation("新增菜单")
    @PostMapping
    public Result<Void> add(@RequestBody SysMenu menu) {
        menuService.insertMenu(menu);
        return Result.success();
    }

    @ApiOperation("修改菜单")
    @PutMapping
    public Result<Void> edit(@RequestBody SysMenu menu) {
        menuService.updateMenu(menu);
        return Result.success();
    }

    @ApiOperation("删除菜单")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return Result.success();
    }
}



