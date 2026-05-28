package com.ttl.farm_system.controller;

import com.ttl.farm_common.result.BaseResult;
import com.ttl.farm_common.util.SecurityUtil;
import com.ttl.farm_system.entity.User;
import com.ttl.farm_system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

/*
* 个人中心控制器
* 提供用户个人信息管理相关接口
* */
@RestController
@RequestMapping("/personal")
public class PersonalController {

    @Autowired
    private UserService userService;

    /**
     * 查询当前用户的个人信息
     * @return 当前用户的个人信息
     */
    @GetMapping("/info")
    public BaseResult<User> getUserInfo(){
        //获取当前用户登录名
        String userName = SecurityUtil.getUserName();
        //根据用户名查询用户信息
        User user = userService.findByUserName(userName);
        //返回用户信息
        return BaseResult.ok(user);
    }

    /**
     * 在个人中心修改用户信息
     * @param user 修改的用户信息
     * @return 操作结果
     */
    @PutMapping("/update")
    public BaseResult updateUserInfo(@RequestBody User user){
        //获取当前用户的登录名
        user.setUserName(SecurityUtil.getUserName());
        //修改信息
        userService.updateCurrentUserInfo(user);
        return BaseResult.ok();
    }

    /**
     * 修改当前用户的密码
     * @param currentPassword 当前密码
     * @param newPassword 新密码
     * @param confirmPassword 二次输入的新密码
     * @return 操作结果
     */
    @PutMapping("/password")
    public BaseResult updatePassword(
            @RequestParam("currentPassword") String currentPassword,
            @RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword){
        //获取当前用户名
        String userName = SecurityUtil.getUserName();
        //修改用户密码
        userService.updateCurrentUserPassword(currentPassword, newPassword, confirmPassword,userName);
        return BaseResult.ok();
    }

}
