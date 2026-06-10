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

import java.time.LocalDate;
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

        // 管理员注册：需等待现有管理员审批，不创建住户记录
        if (user.getRole() != null && user.getRole() == 1) {
            user.setPwd(MD5Util.encrypt(user.getPwd()));
            user.setStatus(1);
            user.setApprovalStatus(0);  // 待审批
            userMapper.insert(user);
            return user;
        }

        // 普通住户注册逻辑（保持不变）
        Integer residentType = user.getResidentType();
        if (residentType != null && residentType == 1) {
            Resident existingHolder = residentMapper.findHouseholderByRoom(
                    user.getBuildingId(), user.getUnit(), user.getRoom());
            if (existingHolder != null) {
                throw new RuntimeException("该房间已存在户主「" + existingHolder.getName()
                        + "」，请选择「成员」身份注册");
            }
        }

        user.setPwd(MD5Util.encrypt(user.getPwd()));
        user.setRole(2);
        user.setStatus(1);
        user.setApprovalStatus(1);  // 住户自动通过

        // 若未填写真实姓名，默认使用用户名
        if (user.getRealName() == null || user.getRealName().isEmpty()) {
            user.setRealName(user.getUsername());
        }

        userMapper.insert(user);

        // 自动创建住户记录
        List<Building> buildings = buildingMapper.findAll();
        if (!buildings.isEmpty()) {
            Resident resident = new Resident();
            resident.setUserId(user.getUserId());
            resident.setName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            resident.setPhone(user.getPhone() != null ? user.getPhone() : "");
            resident.setIdCard("待完善");
            resident.setBuildingId(user.getBuildingId() != null ? user.getBuildingId() : buildings.get(0).getBuildingId());
            resident.setUnit(user.getUnit() != null ? user.getUnit() : "待分配");
            resident.setRoom(user.getRoom() != null ? user.getRoom() : "待分配");
            resident.setResidentType(residentType != null ? residentType : 2);
            resident.setGender(user.getGender() != null ? user.getGender() : "未设置");
            // 入住时间：优先使用用户选择的日期，未选则默认当天
            LocalDate checkTime = LocalDate.now();
            if (user.getCheckTime() != null && !user.getCheckTime().isEmpty()) {
                try {
                    checkTime = LocalDate.parse(user.getCheckTime());
                } catch (Exception ignored) {}
            }
            resident.setCheckTime(checkTime);
            residentMapper.insert(resident);
        }
        return user;
    }

    @Override
    public User login(String account, String password) {
        // 支持用户名、手机号或姓名登录
        User user = userMapper.findByUsername(account);
        if (user == null) {
            user = userMapper.findByPhone(account);
        }
        if (user == null) {
            user = userMapper.findByRealName(account);
        }
        if (user == null) {
            throw new RuntimeException("账号不存在");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }
        if (user.getRole() == 1 && user.getApprovalStatus() != null && user.getApprovalStatus() == 0) {
            throw new RuntimeException("管理员账号正在等待审批，请耐心等待");
        }
        if (user.getRole() == 1 && user.getApprovalStatus() != null && user.getApprovalStatus() == 2) {
            throw new RuntimeException("管理员注册申请已被拒绝");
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

    @Override
    public List<User> findPendingAdmins() {
        return userMapper.findPendingAdmins();
    }

    @Override
    public List<User> findAllAdmins() {
        return userMapper.findAllAdmins();
    }

    @Override
    public boolean approveAdmin(Integer userId, Integer approvalStatus, Integer approvedBy) {
        userMapper.updateApprovalStatus(userId, approvalStatus, approvedBy);
        return true;
    }

    @Override
    public boolean updateProfile(Integer userId, String realName, String phone) {
        User user = new User();
        user.setUserId(userId);
        user.setRealName(realName);
        user.setPhone(phone);
        userMapper.update(user);
        return true;
    }
}
