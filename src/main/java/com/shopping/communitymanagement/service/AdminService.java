package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.Admin;

/**
 * 管理员服务接口
 */
public interface AdminService {

    Admin findByUserId(Integer userId);
}
