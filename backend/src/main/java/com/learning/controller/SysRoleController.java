package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.SysRole;
import com.learning.service.SysRoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "角色管理")
@RestController
@RequestMapping("/system/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @ApiOperation("分页查询角色列表")
    @GetMapping("/list")
    public Result<PageResult<SysRole>> list(SysRole role,
                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(roleService.selectRolePage(role, pageNum, pageSize));
    }

    @ApiOperation("获取所有角色列表")
    @GetMapping("/all")
    public Result<List<SysRole>> listAll() {
        return Result.success(roleService.selectRoleList());
    }

    @ApiOperation("获取角色详情")
    @GetMapping("/{id}")
    public Result<SysRole> getInfo(@PathVariable Long id) {
        return Result.success(roleService.selectRoleById(id));
    }

    @ApiOperation("新增角色")
    @PostMapping
    public Result<Void> add(@RequestBody SysRole role) {
        roleService.insertRole(role);
        return Result.success();
    }

    @ApiOperation("修改角色")
    @PutMapping
    public Result<Void> edit(@RequestBody SysRole role) {
        roleService.updateRole(role);
        return Result.success();
    }

    @ApiOperation("删除角色")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success();
    }
}



