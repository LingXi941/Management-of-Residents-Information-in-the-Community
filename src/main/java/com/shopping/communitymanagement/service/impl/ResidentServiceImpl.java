package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.mapper.ResidentMapper;
import com.shopping.communitymanagement.service.ResidentService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 住户信息服务实现
 */
@Service
public class ResidentServiceImpl implements ResidentService {

    private final ResidentMapper residentMapper;

    public ResidentServiceImpl(ResidentMapper residentMapper) {
        this.residentMapper = residentMapper;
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
    public Resident add(Resident resident) {
        residentMapper.insert(resident);
        return resident;
    }

    @Override
    public Resident updateByAdmin(Resident resident) {
        Resident old = residentMapper.findById(resident.getResidentId());
        if (old == null) {
            throw new RuntimeException("住户信息不存在");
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
        old.setPhone(resident.getPhone());
        old.setEmergency(resident.getEmergency());
        residentMapper.update(old);
        return old;
    }

    @Override
    public boolean deleteById(Integer residentId) {
        residentMapper.deleteById(residentId);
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

    /** 身份证脱敏：保留前3位和后4位 */
    private String desensitizeIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) return idCard;
        return idCard.substring(0, 3) + "****" + idCard.substring(idCard.length() - 4);
    }

    /** 手机号脱敏：保留前3位和后4位 */
    private String desensitizePhone(String phone) {
        if (phone == null || phone.length() < 8) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
