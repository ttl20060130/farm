package com.ttl.farm_system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ttl.farm_common.exception.BusException;
import com.ttl.farm_common.result.CodeEnum;
import com.ttl.farm_system.entity.Permission;
import com.ttl.farm_system.entity.Role;
import com.ttl.farm_system.entity.User;
import com.ttl.farm_system.mapper.PermissionMapper;
import com.ttl.farm_system.mapper.RoleMapper;
import com.ttl.farm_system.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RoleMapper roleMapper;
    @Autowired
    private PermissionMapper permissionMapper;
    @Autowired
    private PasswordEncoder encoder;

    /**
     * 根据id查询用户
     * @param id
     * @return 查询到的用户
     */
    public User findById(long id) {

        //查询用户的基本信息
        User user = userMapper.selectById(id);
        if (user != null){
            //查询用户的角色id列表
            List<Long> roleIds = userMapper.selectUserRoleIds(user.getUserId());
            if(roleIds != null &&  !roleIds.isEmpty()){
                //查询角色详细信息
                List<Role> roles = roleMapper.selectBatchIds(roleIds);
                //为每个角色查询权限信息
                for (Role role : roles) {
                    List<Long> permissionIds = roleMapper.selectRolePermissionIds(role.getRoleId());
                    if (permissionIds != null && !permissionIds.isEmpty()){
                        //查询权限的详细信息
                        List<Permission> permissions = permissionMapper.selectBatchIds(permissionIds);
                        //将权限信息传到角色当中
                        role.setPermissions(permissions);

                    }
                }
                //向用户传递所有角色
                user.setRoles(roles);
            }
        }
        return user;
    }

    /**
     * 添加用户
     * @param user 用户信息
     * @return 操作结果
     */
    public boolean addUser(User user){
        //检查用户名是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name",user.getUserName());
        User existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null){
            throw new BusException(CodeEnum.SYS_USER_EXIST);
        }
        /*
        设置默认值
        */
        //创建时间
        user.setCreateTime(LocalDateTime.now());
        //用户状态
        user.setStatus("0");
        //默认密码
        if (StringUtils.hasText(user.getPassword())){
            user.setPassword("123456");
        }
        //密码加密
        String encodePassword = encoder.encode(user.getPassword());
        user.setPassword(encodePassword);

        //保存用户
        return userMapper.insert(user) > 0;
    }

    /**
     * 修改用户
     * @param user 用户信息
     * @return 是否成功
     */
    public boolean updateUser(User user){
        //检查用户名是否重复(排除自己)
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name",user.getUserName()).ne("user_id",user.getUserId());
        User existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null){
            throw new BusException(CodeEnum.SYS_USER_EXIST);
        }
        //设置更新时间
        user.setUpdateTime(LocalDateTime.now());
        //如果密码为空，则不更新密码
        if (!StringUtils.hasText(user.getPassword())){
            user.setPassword(null);
        }else {
            //密码加密
            String encodePassword = encoder.encode(user.getPassword());
            user.setPassword(encodePassword);
        }

        return userMapper.updateById(user) > 0;
    }

    /**
     * 重置密码
     * @param userId 用户id
     * @param newPassword 新密码
     * @return 是否成功
     */
    public boolean resetPassword(Long userId,String newPassword){
        User user = new User();
        user.setUserId(userId);
        user.setPassword(newPassword);
        user.setPwdUpdateDate(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.updateById(user) > 0;
    }

    /**
     * 修改用户状态
     * @param userId 用户id
     * @param status 新状态
     * @return 是否成功
     */
    public boolean updateStatus(Long userId,String status){
        User user = new User();
        user.setUserId(userId);
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.updateById(user) > 0;
    }

    /**
     * 删除用户
     * @param ids 需要删除用户的集合
     * @return 操作结果
     */
    public boolean deleteUser(List<Long> ids){
        /*
        * 1.删除用户角色管理
        */
        userMapper.deleteUserRoleByUserId(ids);
        //2.删除用户
        return userMapper.deleteBatchIds(ids) > 0;

    }

    /**
     * 分页查询用户
     * @param page 当前页
     * @param size 每页大小
     * @param username 查询的用户名
     * @param status 查询用户的状态
     * @return 查询到分页结果
     */
    public IPage<User> findUserPage(int page, int size, String username, String status){
        Page<User> pageObj = new Page<>(page, size);

        QueryWrapper<User> queryWrapper = new QueryWrapper<>();

        if (StringUtils.hasText(username)){
            queryWrapper
                    .like("user_name",username).
                    or()
                    .like("nick_name",username);
        }
        if (StringUtils.hasText(status)){
            queryWrapper.eq("status",status);
        }
        queryWrapper.orderByDesc("create_time");
        return userMapper.selectPage(pageObj,queryWrapper);
    }

    /**
     * 给用户分配角色
     * @param userId 用户的id
     * @param roleIds 角色的id列表
     * @return 操作结果
     */
    public boolean assignRoles(Long userId,List<Long> roleIds){
        //删除用户已有的角色关联
        userMapper.deleteUserRoleByUserId(List.of(userId));
        //插入新的角色关联
        if (roleIds != null && !roleIds.isEmpty()){
            userMapper.insertUserRoles(userId,roleIds);
        }
        return true;
    }

    /**
     * 根据用户名查询用户
     * @param userName 用户名
     * @return 用户
     */
    public User findByUserName(String userName){
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name",userName);
        return userMapper.selectOne(queryWrapper);
    }

    /**
     * 根据用户名查询所有的用户权限
     * @param username 用户名
     * @return 权限列表
     */
    public List<Permission> findAllPermission(String username){
        return userMapper.selectUserPermissions(username);
    }

    /**
     * 根据用户名来修改当前用户的个人信息
     * @param user 用户信息
     * @return 更新结果
     */
    public boolean updateCurrentUserInfo(User user){
        //1.根据用户名查询当前用户
        User currentUser = findByUserName(user.getUserName());
        if (currentUser == null){
            throw new BusException(CodeEnum.PERSONAL_USER_NOT_FOUND);
        }
        //2.修改数据
        if (user.getNickName() != null){
            currentUser.setNickName(user.getNickName());
        }
        if (user.getPhonenumber() != null){
            currentUser.setPhonenumber(user.getPhonenumber());
        }
        if (user.getEmail() != null){
            currentUser.setEmail(user.getEmail());
        }
        if (user.getSex() != null){
            currentUser.setSex(user.getSex());
        }
        currentUser.setUpdateBy(user.getUpdateBy());
        currentUser.setUpdateTime(LocalDateTime.now());
        //3.执行更新
        return userMapper.updateById(currentUser) > 0;
    }


    /**
     * 修改当前用户密码
     * @param currentPassword 当前用户旧密码
     * @param newPassword 新密码
     * @param confirmPassword 二次输入的新密码
     * @param currentUsername 用户名
     * @return
     */
    public boolean updateCurrentUserPassword(
            String currentPassword,
            String newPassword,
            String confirmPassword,
            String currentUsername){
        //参数校验
        if (!StringUtils.hasText(currentPassword) || !StringUtils.hasText(newPassword)){
            throw new BusException(CodeEnum.PERSONAL_PASSWORD_EMPTY);
        }
        if (!newPassword.equals(confirmPassword)){
            throw new BusException(CodeEnum.PERSONAL_PASSWORD_NOT_MATCH);
        }
        //根据用户名查询用户信息
        User user = findByUserName(currentUsername);
        if (user == null){
            throw  new BusException(CodeEnum.PERSONAL_USER_NOT_FOUND);
        }
        //验证当前密码是否正确
        if (!encoder.matches(currentPassword, user.getPassword())){
            throw new BusException(CodeEnum.PERSONAL_PASSWORD_ERROR);
        }
        //更新密码
        String encodeNewPassword = encoder.encode(newPassword);
        user.setPassword(encodeNewPassword);
        user.setPwdUpdateDate(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setUpdateBy(currentUsername);

        return userMapper.updateById(user) > 0;
    }

}
