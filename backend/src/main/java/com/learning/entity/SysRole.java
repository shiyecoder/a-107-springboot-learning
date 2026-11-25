package com.learning.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 角色实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 角色ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 角色名称 */
    private String roleName;

    /** 角色权限标识 */
    private String roleKey;

    /** 显示顺序 */
    private Integer sort;

    /** 状态（0禁用 1正常） */
    private Integer status;

    /** 备注 */
    private String remark;

    /** 菜单ID列表（非数据库字段） */
    @TableField(exist = false)
    private List<Long> menuIds;
}








