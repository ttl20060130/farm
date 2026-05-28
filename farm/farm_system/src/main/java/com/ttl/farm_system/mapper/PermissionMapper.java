package com.ttl.farm_system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttl.farm_system.entity.Permission;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public interface PermissionMapper extends BaseMapper<Permission> {

    /**
     * 根据权限id列表批量删除角色权限关联
     * @param permissionIds 权限id列表
     */
    void deleteRolePermissionByPermissionIds(@Param("permissionIds") List<Long> permissionIds);

}
