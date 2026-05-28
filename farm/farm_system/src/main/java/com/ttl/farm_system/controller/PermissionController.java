package com.ttl.farm_system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ttl.farm_common.result.BaseResult;
import com.ttl.farm_system.entity.Permission;
import com.ttl.farm_system.log.BusinessType;
import com.ttl.farm_system.log.Log;
import com.ttl.farm_system.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/*
    后台权限
 */
@RestController
@RequestMapping("/permission")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    /**
     * 分页查询权限
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @param permissionName 权限名称，可选
     * @return 权限的分页数据
     */
    @GetMapping("list")
    public BaseResult<IPage<Permission>> getPermissionList(
            @RequestParam(value = "pageNum",defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize",defaultValue = "10") int pageSize,
            @RequestParam(value = "permissionName",required = false) String permissionName){
        IPage<Permission> permissionPage = permissionService.findPermissionPage(pageNum, pageSize, permissionName);
        return BaseResult.ok(permissionPage);
    }

    /**
     * 根据id查询权限
     * @param id 权限id
     * @return 权限信息
     */
    @GetMapping("/getPermissionById")
    public BaseResult<Permission> findPermissionById(@RequestParam("id") Long id){
        Permission permission = permissionService.findById(id);
        return BaseResult.ok(permission);
    }

    /**
     * 获取所有的权限
     * @return 权限列表
     */
    @GetMapping("/all")
    public BaseResult<List<Permission>> getAllPermissions(){
        List<Permission> permissions = permissionService.findAllPermission();
        return BaseResult.ok(permissions);
    }

    /**
     * 获取权限的下拉列表，这里的权限只包含权限id和权限名
     * @return 权限列表
     */
    @GetMapping("/selectList")
    public BaseResult<List<Permission>> selectList(){
        List<Permission> permission = permissionService.getPermissionSelectList();
        return BaseResult.ok(permission);
    }

    /**
     * 新增权限
     * @param permission 权限信息
     * @return 操作结果
     */
    @Log(title = "权限管理",businessType = BusinessType.INSERT)
    @PostMapping("/addPermission")
    public BaseResult addPermission(@RequestBody Permission permission){
        permissionService.addPermission(permission);
        return BaseResult.ok();
    }

    /**
     * 修改权限
     * @param permission 权限信息
     * @return 操作结果
     */
    @Log(title = "权限管理",businessType = BusinessType.UPDATE)
    @PutMapping("/updatePermission")
    public BaseResult updatePermission(@RequestBody Permission permission){
        permissionService.updatePermission(permission);
        return BaseResult.ok();
    }

    /**
     * 删除权限
     * @param ids 权限id的字符串，多个id以逗号分割
     * @return 操作结果
     */
    @Log(title = "权限管理",businessType = BusinessType.DELETE)
    @DeleteMapping("/deletePermission")
    public BaseResult deletePermission(@RequestParam("ids") String ids){
        //将字符串的集合改成list的集合
        List<Long> idList = Arrays.stream(ids.split(","))
                            .map(Long::parseLong)
                            .collect(Collectors.toList());
        permissionService.deletePermission(idList);
        return BaseResult.ok();
    }

}
