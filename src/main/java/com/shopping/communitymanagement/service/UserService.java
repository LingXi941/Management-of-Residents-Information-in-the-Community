package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.User;
import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /** 用户注册 */
    User register(User user);

    /** 用户登录（支持用户名或手机号） */
    User login(String account, String password);

    /** 根据 ID 查询 */
    User findById(Integer userId);

    /** 修改密码 */
    boolean changePwd(Integer userId, String oldPwd, String newPwd);

    /** 启用/禁用账号 */
    boolean toggleStatus(Integer userId, Integer status);

    /** 查询所有住户账号 */
    List<User> findAllResidents();

    /** 查询待审批管理员 */
    List<User> findPendingAdmins();

    /** 查询所有管理员（含审批信息） */
    List<User> findAllAdmins();

    /** 审批管理员注册（通过/拒绝，记录审批人） */
    boolean approveAdmin(Integer userId, Integer approvalStatus, Integer approvedBy);

    /** 更新个人资料（姓名、手机号） */
    boolean updateProfile(Integer userId, String realName, String phone);
}
