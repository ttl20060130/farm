package com.ttl.farm_system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ttl.farm_common.exception.BusException;
import com.ttl.farm_common.result.CodeEnum;
import com.ttl.farm_common.util.SecurityUtil;
import com.ttl.farm_system.entity.Permission;
import com.ttl.farm_system.entity.Role;
import com.ttl.farm_system.entity.User;
import com.ttl.farm_system.mapper.PermissionMapper;
import com.ttl.farm_system.mapper.RoleMapper;
import com.ttl.farm_system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
@Transactional
public class RoleService {

    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 分页查询角色
     * @param page 当前页
     * @param size 每页条数
     * @param roleName 角色名称
     * @param status 角色状态
     * @return 角色分页数据
     */
    public IPage<Role> findRolePage(int page,int size,String roleName,String status){
        Page<Role> pageObj = new Page<>(page, size);
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(roleName)){
            queryWrapper.like("role_name",roleName);
        }
        if (StringUtils.hasText(status)){
            queryWrapper.eq("status",status);
        }
        queryWrapper.orderByDesc("role_sort");


        return roleMapper.selectPage(pageObj,queryWrapper);
    }

    /**
     * 根据id查询角色（包含角色信息）
     * @param id 角色id
     * @return 角色信息,包含角色列表，如果不存在返回null
     */
    public Role findById(Long id){
        //查询角色的基本信息
        Role role = roleMapper.selectById(id);
        if (role!=null){
            //查询角色对应的权限id列表
            List<Long> permissionIds = roleMapper.selectRolePermissionIds(role.getRoleId());
            if (permissionIds!=null && !permissionIds.isEmpty()){
                //查询权限对象列表
                List<Permission> permissions = permissionMapper.selectBatchIds(permissionIds);
                role.setPermissions(permissions);
            }
        }
        return role;
    }

    /**
     * 新增角色
     * @param role 角色信息
     * @return true是成功，false是失败
     */
    public boolean addRole(Role role){
        //检查角色名称是否是存在的
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_name",role.getRoleName());
        Role existRole = roleMapper.selectOne(queryWrapper);
        if (existRole!=null){
            //角色已经存在
            throw new BusException(CodeEnum.SYS_ROLE_EXIST);
        }
        //给角色添加一些默认数据
        role.setCreateTime(LocalDateTime.now());
        role.setStatus("0");

        return roleMapper.insert(role)>0;
    }

    /**
     * 修改角色
     * @param role 角色信息
     * @return true是成功，false是失败
     */
    public boolean updateRole(Role role){
        //检查角色名称是否相同（排除自己）
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_name",role.getRoleName())
                    .ne("role_id",role.getRoleId());
        Role existRole = roleMapper.selectOne(queryWrapper);
        if (existRole!=null){
            //角色名已经存在
            throw new BusException(CodeEnum.SYS_ROLE_EXIST);
        }
        //设置修改时间
        role.setUpdateTime(LocalDateTime.now());
        role.setStatus("0");
        return roleMapper.updateById(role)>0;
    }

    /**
     * 删除角色
     * @param ids 角色ID列表
     * @return true是成功，false是失败
     */
    public boolean deleteRole(List<Long> ids){
        //删除角色权限关联
        roleMapper.deleteRolePermissionByRoleIds(ids);
        //删除用户角色关联
        roleMapper.deleteUserRolesByRoleIds(ids);
        //删除角色
        return roleMapper.deleteBatchIds(ids) > 0;
    }

    /**
     * 获取角色下拉列表
     * @return 正常状态的角色列表
     */
    public List<Role> getRoleSelectList(){
        QueryWrapper<Role> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status","0"); //0表示状态正常
        queryWrapper.orderByDesc("role_sort");
        queryWrapper.select("role_name","role_id");
        return roleMapper.selectList(queryWrapper);
    }

    /**
     * 修改角色的状态
     * @param id 需要修改角色的id
     * @param status 角色的状态
     * @return true是成功，false是失败
     */
    public boolean updateStatus(Long id,String status){
        Role role = new Role();
        role.setRoleId(id);
        role.setStatus(status);
        role.setUpdateTime(LocalDateTime.now());


        return roleMapper.updateById(role)>0;
    }

    /**
     * 查询已分配该角色的用户列表
     * @param roleId 角色id
     * @param page 当前页
     * @param size 每页显示条数
     * @param userName 用户名称
     * @return 已经分配该角色的用户分页数据
     */
    public IPage<User> getAssignedUsers(Long roleId, int page, int size, String userName){
        Page<User> pageObj = new Page<>(page, size);
        //查询已分配的该角色的用户id列表
        List<Long> userIds = roleMapper.selectRoleUserIds(roleId);
        if (userIds.isEmpty()){
            return pageObj;//返回一个空页面
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("user_id",userIds);
        if (StringUtils.hasText(userName)){
            queryWrapper.like("user_name",userName)
                    .or()
                    .like("nick_name",userName);
        }
        queryWrapper.eq("status","0");//只查询正常状态的用户
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectPage(pageObj,queryWrapper);
    }


    /**
     * 查询未分配该角色的用户列表
     * @param roleId 角色id
     * @param page 当前页
     * @param size 每页显示条数
     * @param userName 用户名称
     * @return 未分配该角色的用户分页数据
     */
    public IPage<User> getUnAssignedUsers(Long roleId,int page,int size,String userName){
        Page<User> pageObj = new Page<>(page, size);
        //查询已分配的该角色的用户id列表
        List<Long> userIds = roleMapper.selectRoleUserIds(roleId);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (!userIds.isEmpty()){
            queryWrapper.notIn("user_id",userIds);
        }
        if (StringUtils.hasText(userName)){
            queryWrapper.like("user_name",userName)
                    .or()
                    .like("nick_name",userName);
        }
        queryWrapper.eq("status","0");//只查询正常状态的用户
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectPage(pageObj,queryWrapper);
    }


    /**
     * 批量选择用户取消角色
     * @param roleId 角色id
     * @param userIds 用户id
     * @return true是成功，false是失败
     */
    public boolean cancelRoleFromUsers(Long roleId,List<Long> userIds){
        if (userIds == null || userIds.isEmpty()){
            return false;
        }
        roleMapper.deleteUserRolesByRoleIdAndUserIds(roleId,userIds);
        return true;
    }

    /**
     * 批量选择用户分配角色
     * @param roleId 角色id
     * @param userIds 用户id
     * @return true是成功，false是失败
     */
    public boolean assignRoleToUsers(Long roleId,List<Long> userIds){
        if (userIds == null || userIds.isEmpty()){
            return false;
        }
        for (Long userId : userIds){
            //检查关联是否存在
            int count = roleMapper.countUserRoleExists(roleId,userId);
            if (count == 0){
                //插入用户关联
                roleMapper.insertUserRole(roleId,userId);
            }
        }
        return true;
    }

    /**
     * 分配权限给角色
     * @param roleId 角色id
     * @param permissionIds 权限id列表
     * @return true是成功，false是失败
     */
    public boolean assignPermission(Long roleId,List<Long> permissionIds){
        //先删除角色的所有权限
        roleMapper.deleteRolePermissionByRoleIds(List.of(roleId));
        //如果permissionIds不为空,则插入新的权限
        if (permissionIds != null && !permissionIds.isEmpty()){
            roleMapper.insertRolePermissions(roleId,permissionIds);
        }
        return true;
    }

    /**
     * 获取角色权限列表
     * @param roleId 角色id
     * @return 角色权限列表
     */
    public List<Permission> getRolePermissions(Long roleId){
        List<Long> permissionIds = roleMapper.selectRolePermissionIds(roleId);
        if (permissionIds != null && !permissionIds.isEmpty()){
            return permissionMapper.selectBatchIds(permissionIds);
        }
        return Arrays.asList();
    }

}
