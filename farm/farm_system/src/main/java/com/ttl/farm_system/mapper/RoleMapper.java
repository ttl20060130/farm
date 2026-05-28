package com.ttl.farm_system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttl.farm_system.entity.Role;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RoleMapper extends BaseMapper<Role> {

    /**
     * 根据角色id查询权限id
     * @param roleId 用户id
     * @return 查询到的权限id集合
     */
    List<Long> selectRolePermissionIds(@Param("roleId") Long roleId);

    /**
     * 根据角色id删除角色与权限的关联
     * @param roleIds 角色id列表
     */
    void deleteRolePermissionByRoleIds(@Param("roleIds") List<Long> roleIds);

    /**
     * 根据角色id删除角色与用户的关联
     * @param roleIds 角色id列表
     */
    void deleteUserRolesByRoleIds(@Param("roleIds") List<Long> roleIds);

    /**
     * 批量插入角色与权限之间的关联
     * @param roleId 角色id
     * @param permissionIds 权限的id列表
     */
    void insertRolePermissions(@Param("roleId") Long roleId,@Param("permissionIds") List<Long> permissionIds);


    /**
     * 根据角色ID查询用户ID列表
     * @param roleId 角色id
     * @return 用户id列表
     */
    List<Long> selectRoleUserIds(@Param("roleId") Long roleId);

    /**
     * 根据角色id和用户ID列表删除用户角色关联
     * @param roleId 角色id
     * @param userIds 用户id列表
     */
    void deleteUserRolesByRoleIdAndUserIds(@Param("roleId")  Long roleId,@Param("userIds") List<Long> userIds);

    /**
     * 检查用户角色关联是否存在
     * @param roleId 角色ID
     * @param userId 用户ID
     * @return 关联数量
     */
    int countUserRoleExists(@Param("roleId") Long roleId,@Param("userId") Long userId);

    /**
     * 插入用户角色关联
     * @param roleId 角色id
     * @param userId 用户id
     */
    void insertUserRole(@Param("roleId") Long roleId,@Param("userId") Long userId);



}
