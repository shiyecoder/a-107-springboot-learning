package com.learning.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.learning.common.PageResult;
import com.learning.common.ResultCode;
import com.learning.entity.SysUser;
import com.learning.exception.BusinessException;
import com.learning.mapper.SysUserMapper;
import com.learning.mapper.SysUserRoleMapper;
import com.learning.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户Service实现
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public SysUser selectByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public PageResult<SysUser> selectUserPage(SysUser user, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = userMapper.selectUserList(user);
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getTotal(), (long) pageNum, (long) pageSize, list);
    }

    @Override
    public SysUser selectUserById(Long id) {
        return userMapper.selectUserById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertUser(SysUser user) {
        // 检查用户名是否已存在
        SysUser existUser = selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setDelFlag(0);
        int rows = userMapper.insert(user);
        
        // 关联角色
        if (user.getRoleIds() != null && user.getRoleIds().size() > 0) {
            userRoleMapper.batchInsert(user.getId(), user.getRoleIds().toArray(new Long[0]));
        }
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(SysUser user) {
        user.setUpdateTime(LocalDateTime.now());
        // 不更新密码
        user.setPassword(null);
        int rows = userMapper.updateById(user);
        
        // 更新角色关联
        if (user.getRoleIds() != null) {
            userRoleMapper.deleteByUserId(user.getId());
            if (user.getRoleIds().size() > 0) {
                userRoleMapper.batchInsert(user.getId(), user.getRoleIds().toArray(new Long[0]));
            }
        }
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long id) {
        userRoleMapper.deleteByUserId(id);
        return removeById(id);
    }

    @Override
    public boolean resetPassword(Long userId, String newPassword) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        return updateById(user);
    }

    @Override
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        }
        return resetPassword(userId, newPassword);
    }

    @Override
    public void updateLoginTime(Long userId) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setLastLoginTime(LocalDateTime.now());
        updateById(user);
    }
}








