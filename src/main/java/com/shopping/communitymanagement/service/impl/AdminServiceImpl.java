package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.Admin;
import com.shopping.communitymanagement.mapper.AdminMapper;
import com.shopping.communitymanagement.service.AdminService;
import org.springframework.stereotype.Service;

/**
 * 管理员服务实现
 */
@Service
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;

    public AdminServiceImpl(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    @Override
    public Admin findByUserId(Integer userId) {
        return adminMapper.findByUserId(userId);
    }
}
