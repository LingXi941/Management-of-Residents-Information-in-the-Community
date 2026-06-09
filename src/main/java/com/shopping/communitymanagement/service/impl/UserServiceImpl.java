package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.common.MD5Util;
import com.shopping.communitymanagement.entity.Building;
import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.mapper.BuildingMapper;
import com.shopping.communitymanagement.mapper.ResidentMapper;
import com.shopping.communitymanagement.mapper.UserMapper;
import com.shopping.communitymanagement.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务实现
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final ResidentMapper residentMapper;
    private final BuildingMapper buildingMapper;

    public UserServiceImpl(UserMapper userMapper, ResidentMapper residentMapper, BuildingMapper buildingMapper) {
        this.userMapper = userMapper;
        this.residentMapper = residentMapper;
        this.buildingMapper = buildingMapper;
    }

    @Override
    @Transactional
    public User register(User user) {
        User exist = userMapper.findByUsername(user.getUsername());
        if (exist != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPwd(MD5Util.encrypt(user.getPwd()));
        user.setRole(2);
        user.setStatus(1);
        userMapper.insert(user);

        // 自动创建住户记录，使用注册时填写的信息
        // 缺失的必填字段（身份证、楼栋、单元、房号）使用待完善占位
        List<Building> buildings = buildingMapper.findAll();
        if (!buildings.isEmpty()) {
            Resident resident = new Resident();
            resident.setUserId(user.getUserId());
            resident.setName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            resident.setPhone(user.getPhone() != null ? user.getPhone() : "");
            resident.setIdCard("待完善");
            resident.setBuildingId(buildings.get(0).getBuildingId());
            resident.setUnit("待分配");
            resident.setRoom("待分配");
            residentMapper.insert(resident);
        }
        return user;
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("账号不存在");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }
        String encryptPwd = MD5Util.encrypt(password);
        if (!encryptPwd.equals(user.getPwd())) {
            throw new RuntimeException("密码错误");
        }
        user.setPwd(null);
        return user;
    }

    @Override
    public User findById(Integer userId) {
        return userMapper.findById(userId);
    }

    @Override
    public boolean changePwd(Integer userId, String oldPwd, String newPwd) {
        User user = userMapper.findById(userId);
        if (!MD5Util.encrypt(oldPwd).equals(user.getPwd())) {
            throw new RuntimeException("原密码错误");
        }
        userMapper.updatePwd(userId, MD5Util.encrypt(newPwd));
        return true;
    }

    @Override
    public boolean toggleStatus(Integer userId, Integer status) {
        userMapper.updateStatus(userId, status);
        return true;
    }

    @Override
    public List<User> findAllResidents() {
        return userMapper.findAllResidents();
    }
}
