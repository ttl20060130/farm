package com.ttl.farm_system.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ttl.farm_common.result.BaseResult;
import com.ttl.farm_common.util.SecurityUtil;
import com.ttl.farm_system.entity.User;
import com.ttl.farm_system.log.BusinessType;
import com.ttl.farm_system.log.Log;
import com.ttl.farm_system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 根据id查询用户
     * @param id 查询用户的id
     * @return 操作结果
     */
    @GetMapping("/getUserById")
    public BaseResult<User> findById(long id){
        User user = userService.findById(id);
        return BaseResult.ok(user);
    }

    /**
     * 分页查询用户
     * @param pageNum 当前页码，默认1
     * @param pageSize 每页大小，默认10
     * @param userName 用户名，可选
     * @param status 用户状态，可选
     * @return 用户分页结果
     */
    @GetMapping("/list")
    @PreAuthorize("hasAnyAuthority('/user/list')")
    public BaseResult<IPage<User>> getUserList(
            @RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
            @RequestParam(value = "userName", required = false) String userName,
            @RequestParam(value = "status", required = false) String status) {
        IPage<User> result = userService.findUserPage(pageNum, pageSize, userName, status);
        return BaseResult.ok(result);
    }
    /**
     * 新增用户
     * @param user 用户信息
     * @return 操作结果
     */
    @Log(title = "用户管理",businessType = BusinessType.INSERT)
    @PostMapping("/addUser")
    public BaseResult addUser(@RequestBody User user){
        userService.addUser(user);
        return BaseResult.ok();
    }

    /**
     * 修改用户
     * @param user 用户信息
     * @return 操作结果
     */
    @Log(title = "用户管理",businessType = BusinessType.UPDATE)
    @PutMapping("/updateUser")
    public BaseResult updeteUser(@RequestBody User user){
        userService.updateUser(user);
        return BaseResult.ok();
    }

    /**
     * 重置密码
     * @param userId 需要重置密码的用户id
     * @param newPassword 新密码
     * @return 操作结果
     */
    @Log(title = "用户管理",businessType = BusinessType.UPDATE)
    @PutMapping("/resetPassword")
    public BaseResult resetPassword(Long userId,String newPassword){
        userService.resetPassword(userId,newPassword);
        return BaseResult.ok();
    }

    /**
     * 修改用户的状态
     * @param userId 需要修改用户的id
     * @param status 新状态
     * @return 操作结果
     */
    @Log(title = "用户管理",businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public BaseResult changeStatus(Long userId,String status){
        userService.updateStatus(userId,status);
        return BaseResult.ok();
    }

    /**
     * 删除用户
     * @param ids 用户id字符串,多个id用逗号分割
     * @return 操作结果
     */@Log(title = "用户管理",businessType = BusinessType.DELETE)
    @DeleteMapping("/deleteUser")
    public BaseResult deleteUser(String ids){
        List<Long> idList = Arrays.stream(ids.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        userService.deleteUser(idList);
        return BaseResult.ok();
    }

    /**
     * 分配角色
     * @param userId 用户id
     * @param roleIds 角色列表
     * @return 操作角色
     */
    @Log(title = "用户管理",businessType = BusinessType.UPDATE)
    @PutMapping("/assignRoles")
    public BaseResult assignRoles(@RequestParam("userId") Long userId,
                                  @RequestParam(value = "roleIds",required = false) List<Long> roleIds){
        userService.assignRoles(userId,roleIds);
        return BaseResult.ok();
    }

    /**
     * 获取当前登录的用户名
     * @return 用户名
     */
    @GetMapping("/getUsername")
    public BaseResult<String> getUsername(){
        String userName = SecurityUtil.getUserName();
        return BaseResult.ok(userName);
    }




}
