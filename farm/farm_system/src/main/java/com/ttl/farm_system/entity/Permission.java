package com.ttl.farm_system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 权限表 sys_permission
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("sys_permission")
public class Permission {

    /** 权限ID */
    @TableId(value = "permission_id",type = IdType.AUTO)
    private Long permissionId;

    /** 权限名称 */
    private String permissionName;

    /** 权限路径 */
    private String component;

    /** 创建者 */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新者 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 备注 */
    private String remark;
}