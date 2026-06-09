package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.User;
import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /** 用户注册 */
    User register(User user);

    /** 用户登录 */
    User login(String username, String password);

    /** 根据 ID 查询 */
    User findById(Integer userId);

    /** 修改密码 */
    boolean changePwd(Integer userId, String oldPwd, String newPwd);

    /** 启用/禁用账号 */
    boolean toggleStatus(Integer userId, Integer status);

    /** 查询所有住户账号 */
    List<User> findAllResidents();
}
