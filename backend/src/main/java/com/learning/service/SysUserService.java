package com.learning.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.learning.common.PageResult;
import com.learning.entity.SysUser;

/**
 * 用户Service接口
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 根据用户名查询用户
     */
    SysUser selectByUsername(String username);

    /**
     * 分页查询用户列表
     */
    PageResult<SysUser> selectUserPage(SysUser user, Integer pageNum, Integer pageSize);

    /**
     * 根据ID查询用户详情
     */
    SysUser selectUserById(Long id);

    /**
     * 新增用户
     */
    boolean insertUser(SysUser user);

    /**
     * 修改用户
     */
    boolean updateUser(SysUser user);

    /**
     * 删除用户
     */
    boolean deleteUser(Long id);

    /**
     * 重置密码
     */
    boolean resetPassword(Long userId, String newPassword);

    /**
     * 修改密码
     */
    boolean updatePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 更新用户最后登录时间
     */
    void updateLoginTime(Long userId);
}








