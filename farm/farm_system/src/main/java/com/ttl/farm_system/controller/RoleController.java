package com.ttl.farm_system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ttl.farm_common.result.BaseResult;
import com.ttl.farm_system.entity.Permission;
import com.ttl.farm_system.entity.Role;
import com.ttl.farm_system.entity.User;
import com.ttl.farm_system.log.BusinessType;
import com.ttl.farm_system.log.Log;
import com.ttl.farm_system.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/*
    后台角色
 */
@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    /**
     * 分页查询角色
     * @param pageNum 当前页面，默认为1
     * @param pageSize 页面显示条数，默认为10
     * @param roleName 角色名称
     * @param status 角色状态
     * @return 角色分页数据
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyAuthority('/role/list')")
    public BaseResult<IPage<Role>> getRoleList(
            @RequestParam(value = "pageNum",defaultValue = "1")int pageNum,
            @RequestParam(value = "pageSize",defaultValue = "10")int pageSize,
            @RequestParam(value = "roleName",required = false)String roleName,
            @RequestParam(value = "status",required = false)String status
            ){
        IPage<Role> result = roleService.findRolePage(pageNum, pageSize, roleName, status);
        return BaseResult.ok(result);
    }

    /**
     * 根据id查询角色
     * @param id 角色id
     * @return 角色信息
     */
    @GetMapping("/getRoleById")
    public BaseResult<Role> getById(@RequestParam("id") Long id){
        Role role = roleService.findById(id);
        return BaseResult.ok(role);
    }

    /**
     * 添加角色
     * @param role 角色信息
     * @return 操作结果
     */
    @Log(title = "角色管理",businessType = BusinessType.INSERT)
    @PostMapping("/addRole")
    public BaseResult addRole(@RequestBody Role role){
        roleService.addRole(role);
        return BaseResult.ok("角色添加成功");
    }

    /**
     * 修改角色
     * @param role 角色信息
     * @return 操作结果
     */
    @Log(title = "角色管理",businessType = BusinessType.UPDATE)
    @PutMapping("/updateRole")
    public BaseResult updeteRole(@RequestBody Role role){
        roleService.updateRole(role);
        return BaseResult.ok("角色修改成功");
    }

    /**
     * 删除角色
     * @param ids 角色id集合，多个id以逗号分割
     * @return 操作结果
     */
    @Log(title = "角色管理",businessType = BusinessType.DELETE)
    @DeleteMapping("/deleteRole")
    public BaseResult deleteRole(String ids){
        List<Long> idsList = Arrays.stream(ids.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());
        roleService.deleteRole(idsList);
        return BaseResult.ok("删除成功");
    }

    /**
     * 获取角色的下拉列表
     * @return 角色的集合
     */
    @GetMapping("/selectList")
    public BaseResult<List<Role>> getRoleSelectList(){
        List<Role> roles = roleService.getRoleSelectList();
        return BaseResult.ok(roles);
    }

    /**
     * 修改角色状态
     * @param roleId 角色id
     * @param status 角色状态
     * @return 操作结果
     */
    @PutMapping("/changeStatus")
    public BaseResult changeStatus(@RequestParam("roleId") Long roleId,
                                   @RequestParam("status") String status){
        roleService.updateStatus(roleId,status);
        return BaseResult.ok("修改状态成功");
    }

    /**
     * 查询已分配该角色的用户列表
     * @param roleId 用户id
     * @param pageNum 当前页码，默认为1
     * @param pageSize 每页显示条数，默认为10
     * @param userName 用户的名字（可选）
     * @return 已分配该角色的用户分页数据
     */
    @GetMapping("/getAssignUsers")
    public BaseResult<IPage<User>> getAssignUsers(
            @RequestParam("roleId") Long roleId,
            @RequestParam(value = "pageNum",defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize",defaultValue = "10") int pageSize,
            @RequestParam(value = "userName",required = false) String userName){
        IPage<User> result = roleService.getAssignedUsers(roleId, pageNum, pageSize, userName);
        return BaseResult.ok(result);
    }

    /**
     * 查询未分配该角色的用户列表
     * @param roleId 用户id
     * @param pageNum 当前页码，默认为1
     * @param pageSize 每页显示条数，默认为10
     * @param userName 用户的名字（可选）
     * @return 未分配该角色的用户分页数据
     */
    @GetMapping("/getUnassignUsers")
    public BaseResult<IPage<User>> getUnAssignUsers(
            @RequestParam("roleId") Long roleId,
            @RequestParam(value = "pageNum",defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize",defaultValue = "10") int pageSize,
            @RequestParam(value = "userName",required = false) String userName){
        IPage<User> result = roleService.getUnAssignedUsers(roleId, pageNum, pageSize, userName);
        return BaseResult.ok(result);
    }

    /**
     * 批量选择用户取消角色
     * @param roleId 角色id
     * @param userIds 用户id字符串，多个id以字符串分割
     * @return 操作结果
     */
    @DeleteMapping("/cancelRoleFromUsers")
    public BaseResult cancelRoleFromUsers(
            @RequestParam("roleId") Long roleId,
            @RequestParam("userIds") String userIds){
        List<Long> userIdList = Arrays.stream(userIds.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());
        roleService.cancelRoleFromUsers(roleId, userIdList);
        return BaseResult.ok();
    }

    /**
     * 批量选择用户分配角色
     * @param roleId 角色id
     * @param userIds 用户id字符串，多个id以字符串分割
     * @return 操作结果
     */
    @PostMapping("/assignRoleToUsers")
    public BaseResult assignRoleToUsers(
            @RequestParam("roleId") Long roleId,
            @RequestParam("userIds") String userIds){
        List<Long> userIdList = Arrays.stream(userIds.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());
        roleService.assignRoleToUsers(roleId, userIdList);
        return BaseResult.ok();
    }

    /**
     * 分配权限给角色
     * @param roleId 角色id
     * @param permissionIds 分配的权限集合
     * @return 操作结果
     */
    @PutMapping("/assignPermissions")
    public BaseResult assignPermissions(@RequestParam("roleId")Long roleId,
                                        @RequestParam("permissionIds") String permissionIds){
        List<Long> permissionIdList = Arrays.stream(permissionIds.split(","))
                .map(Long::valueOf)
                .collect(Collectors.toList());
        roleService.assignPermission(roleId, permissionIdList);
        return BaseResult.ok();
    }

    /**
     * 获取角色的权限列表
     * @param roleId 角色id
     * @return 权限列表
     */
    @GetMapping("/getRolePermissions")
    public BaseResult<List<Permission>> getRolePermissions(@RequestParam("roleId") Long roleId){
        List<Permission> permissions = roleService.getRolePermissions(roleId);
        return BaseResult.ok(permissions);
    }

}
