package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.common.MD5Util;
import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.mapper.FileMapper;
import com.shopping.communitymanagement.mapper.PaymentMapper;
import com.shopping.communitymanagement.mapper.ResidentMapper;
import com.shopping.communitymanagement.mapper.UserMapper;
import com.shopping.communitymanagement.service.ResidentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResidentServiceImpl implements ResidentService {

    private final ResidentMapper residentMapper;
    private final PaymentMapper paymentMapper;
    private final UserMapper userMapper;
    private final FileMapper fileMapper;

    public ResidentServiceImpl(ResidentMapper residentMapper, PaymentMapper paymentMapper,
                               UserMapper userMapper, FileMapper fileMapper) {
        this.residentMapper = residentMapper;
        this.paymentMapper = paymentMapper;
        this.userMapper = userMapper;
        this.fileMapper = fileMapper;
    }

    @Override
    public Map<String, Object> selectPage(String name, Integer buildingId, int page, int size) {
        int offset = (page - 1) * size;
        List<Resident> list = residentMapper.selectPage(name, buildingId, offset, size);
        int total = residentMapper.countPage(name, buildingId);
        for (Resident r : list) {
            r.setIdCard(desensitizeIdCard(r.getIdCard()));
            r.setPhone(desensitizePhone(r.getPhone()));
        }
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    @Override
    public Resident findById(Integer residentId) {
        return residentMapper.findById(residentId);
    }

    @Override
    public Resident findByUserId(Integer userId) {
        return residentMapper.findByUserId(userId);
    }

    @Override
    @Transactional
    public Map<String, Object> add(Resident resident) {
        if (resident.getResidentType() != null && resident.getResidentType() == 1) {
            checkHouseholderUnique(resident.getBuildingId(), resident.getUnit(),
                    resident.getRoom(), null);
        }

        // 自动创建用户账号（以手机号作为登录账号）
        String username = (resident.getPhone() != null && !resident.getPhone().isEmpty())
                ? resident.getPhone() : "user_" + System.currentTimeMillis();
        if (userMapper.findByUsername(username) != null) {
            username = username + "_" + (System.currentTimeMillis() % 10000);
        }

        String pwd = (resident.getPassword() != null && !resident.getPassword().isEmpty())
                ? resident.getPassword() : "123456";

        User user = new User();
        user.setUsername(username);
        user.setPwd(MD5Util.encrypt(pwd));
        user.setRealName(resident.getName());
        user.setPhone(resident.getPhone());
        user.setRole(2);
        user.setStatus(1);
        user.setApprovalStatus(1);
        userMapper.insert(user);

        // 先插入住户记录，再回填 user_id
        resident.setUserId(null);
        residentMapper.insert(resident);
        residentMapper.updateUserId(resident.getResidentId(), user.getUserId());
        resident.setUserId(user.getUserId());

        // 返回住户对象和实际生成的用户名
        Map<String, Object> result = new HashMap<>();
        result.put("resident", resident);
        result.put("username", username);
        return result;
    }

    @Override
    public Resident updateByAdmin(Resident resident) {
        Resident old = residentMapper.findById(resident.getResidentId());
        if (old == null) {
            throw new RuntimeException("住户信息不存在");
        }
        if (resident.getResidentType() != null && resident.getResidentType() == 1) {
            checkHouseholderUnique(resident.getBuildingId(), resident.getUnit(),
                    resident.getRoom(), resident.getResidentId());
        }
        residentMapper.update(resident);
        return resident;
    }

    @Override
    public Resident updateByUser(Resident resident) {
        Resident old = residentMapper.findById(resident.getResidentId());
        if (old == null) {
            throw new RuntimeException("住户信息不存在");
        }
        old.setName(resident.getName());
        old.setGender(resident.getGender());
        old.setIdCard(resident.getIdCard());
        old.setPhone(resident.getPhone());
        old.setEmergency(resident.getEmergency());
        residentMapper.update(old);
        return old;
    }

    @Override
    @Transactional
    public boolean deleteById(Integer residentId) {
        Resident resident = residentMapper.findById(residentId);
        if (resident == null) {
            throw new RuntimeException("住户信息不存在");
        }
        paymentMapper.deleteByResidentId(residentId);
        Integer userId = resident.getUserId();
        if (userId != null) {
            fileMapper.deleteByUploadUser(userId);
        }
        residentMapper.deleteById(residentId);
        if (userId != null) {
            userMapper.deleteById(userId);
        }
        return true;
    }

    @Override
    public List<Resident> findAll() {
        List<Resident> list = residentMapper.findAll();
        for (Resident r : list) {
            r.setIdCard(desensitizeIdCard(r.getIdCard()));
            r.setPhone(desensitizePhone(r.getPhone()));
        }
        return list;
    }

    @Override
    public void changeResidentType(Integer residentId, Integer residentType) {
        Resident resident = residentMapper.findById(residentId);
        if (resident == null) {
            throw new RuntimeException("住户信息不存在");
        }
        if (residentType == 1) {
            checkHouseholderUnique(resident.getBuildingId(), resident.getUnit(),
                    resident.getRoom(), residentId);
        }
        residentMapper.updateResidentType(residentId, residentType);
    }

    private void checkHouseholderUnique(Integer buildingId, String unit, String room, Integer excludeId) {
        Resident householder = residentMapper.findHouseholderByRoom(buildingId, unit, room);
        if (householder != null && !householder.getResidentId().equals(excludeId)) {
            throw new RuntimeException("该房间（" + unit + "单元" + room + "室）已存在户主「"
                    + householder.getName() + "」，一个房间只能有一个户主");
        }
    }

    private String desensitizeIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) return idCard;
        return idCard.substring(0, 3) + "****" + idCard.substring(idCard.length() - 4);
    }

    private String desensitizePhone(String phone) {
        if (phone == null || phone.length() < 8) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
