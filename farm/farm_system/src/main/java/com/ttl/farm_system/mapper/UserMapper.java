package com.ttl.farm_system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ttl.farm_system.entity.Permission;
import com.ttl.farm_system.entity.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户id列表批量删除用户角色关联
     * @param ids 用户id列表
     */
    void deleteUserRoleByUserId(@Param("userIds") List<Long> ids);

    /**
     * 根据用户的id查询对应的角色id
     * @param userId 用户id
     * @return 角色的id列表
     */
    List<Long> selectUserRoleIds(@Param("userId") Long userId);

    /**
     * 批量插入用户角色关联
     * @param userId 用户id
     * @param roleIds 角色的id列表
     */
    void insertUserRoles(@Param("userId")Long userId,@Param("roleIds")List<Long>  roleIds);

    /**
     * 根据用户名查询权限列表
     * @param username 用户名
     * @return 权限列表
     */
    List<Permission> selectUserPermissions(String username);


}
