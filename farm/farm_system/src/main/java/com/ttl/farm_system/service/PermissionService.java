package com.ttl.farm_system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ttl.farm_common.exception.BusException;
import com.ttl.farm_common.result.CodeEnum;
import com.ttl.farm_system.entity.Permission;
import com.ttl.farm_system.mapper.PermissionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/*
 后台权限服务类
 */
@Service
@Transactional
public class PermissionService {

    @Autowired
    private PermissionMapper permissionMapper;

    /**
     * 分页查询权限
     * @param page 当前页
     * @param size 每页大小
     * @param permissionName 权限名(可选)
     * @return 权限分页结果
     */
    public IPage<Permission> findPermissionPage(int page,int size,String permissionName){
        Page<Permission> pageObj = new Page<>(page, size);
        QueryWrapper<Permission> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(permissionName)){
            queryWrapper.like("permission_name",permissionName);
        }
        queryWrapper.orderByDesc("permission_id");
        return permissionMapper.selectPage(pageObj,queryWrapper);
    }

    /**
     * 根据id查询权限
     * @param id 权限id
     * @return 权限信息
     */
    public Permission findById(Long id){
        return permissionMapper.selectById(id);
    }


    /**
     * 获取所有权限
     * @return 权限列表
     */
    public List<Permission> findAllPermission(){
        QueryWrapper<Permission> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("permission_id");
        return permissionMapper.selectList(queryWrapper);
    }

    /**
     * 获取权限的下拉列表
     * @return 权限列表
     */
    public List<Permission> getPermissionSelectList(){
        QueryWrapper<Permission> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("permission_id","permission_name");
        queryWrapper.orderByDesc("permission_id");
        return permissionMapper.selectList(queryWrapper);
    }

    /**
     * 新增权限
     * @param permission 权限信息
     * @return 操作结果，true是成功，false是失败
     */
    public boolean addPermission(Permission permission){
        //检查权限名是否存在
        QueryWrapper<Permission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("permission_name",permission.getPermissionName());
        Permission existPermission = permissionMapper.selectOne(queryWrapper);
        if(existPermission!=null){
            throw new BusException(CodeEnum.SYS_PERMISSION_EXIST);
        }
        //设置默认信息
        permission.setCreateTime(LocalDateTime.now());
        int rows = permissionMapper.insert(permission);
        return rows>0;
    }

    /**
     * 修改权限
     * @param permission 权限信息
     * @return 操作结果，true是成功，false是失败
     */
    public boolean updatePermission(Permission permission){
        //检查权限名是否存在(排除自己)
        QueryWrapper<Permission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("permission_name",permission.getPermissionName());
        queryWrapper.ne("permission_id",permission.getPermissionId());
        Permission existPermission = permissionMapper.selectOne(queryWrapper);
        if (existPermission!=null){
            throw new BusException(CodeEnum.SYS_PERMISSION_EXIST);
        }
        //设置修改时间
        permission.setUpdateTime(LocalDateTime.now());
        return permissionMapper.updateById(permission)>0;
    }

    /**
     * 删除权限
     * @param permissionIds 权限的id列表
     * @return 操作结果，true是成功，false是失败
     */
    public boolean deletePermission(List<Long> permissionIds){
        //删除角色权限关联
        permissionMapper.deleteBatchIds(permissionIds);
        //删除权限
        return permissionMapper.deleteBatchIds(permissionIds)>0;
    }

}
