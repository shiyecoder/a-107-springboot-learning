package com.learning.controller;

import com.learning.common.PageResult;
import com.learning.common.Result;
import com.learning.entity.SysUser;
import com.learning.security.SecurityUtils;
import com.learning.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Api(tags = "用户管理")
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;

    @ApiOperation("分页查询用户列表")
    @GetMapping("/list")
    public Result<PageResult<SysUser>> list(SysUser user,
                                            @RequestParam(defaultValue = "1") Integer pageNum,
                                            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(userService.selectUserPage(user, pageNum, pageSize));
    }

    @ApiOperation("获取用户详情")
    @GetMapping("/{id}")
    public Result<SysUser> getInfo(@PathVariable Long id) {
        return Result.success(userService.selectUserById(id));
    }

    @ApiOperation("新增用户")
    @PostMapping
    public Result<Void> add(@RequestBody SysUser user) {
        userService.insertUser(user);
        return Result.success();
    }

    @ApiOperation("修改用户")
    @PutMapping
    public Result<Void> edit(@RequestBody SysUser user) {
        userService.updateUser(user);
        return Result.success();
    }

    @ApiOperation("删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @ApiOperation("重置密码")
    @PutMapping("/resetPwd")
    public Result<Void> resetPwd(@RequestBody ResetPwdRequest request) {
        userService.resetPassword(request.getUserId(), request.getPassword());
        return Result.success();
    }

    @ApiOperation("修改个人密码")
    @PutMapping("/updatePwd")
    public Result<Void> updatePwd(@RequestBody UpdatePwdRequest request) {
        userService.updatePassword(SecurityUtils.getUserId(), request.getOldPassword(), request.getNewPassword());
        return Result.success();
    }

    @ApiOperation("修改个人信息")
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody SysUser user) {
        user.setId(SecurityUtils.getUserId());
        user.setRoleIds(null);
        userService.updateUser(user);
        return Result.success();
    }

    @Data
    public static class ResetPwdRequest {
        private Long userId;
        private String password;
    }

    @Data
    public static class UpdatePwdRequest {
        private String oldPassword;
        private String newPassword;
    }
}



