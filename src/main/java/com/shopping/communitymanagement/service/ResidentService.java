package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.Resident;
import java.util.List;
import java.util.Map;

/**
 * 住户信息服务接口
 */
public interface ResidentService {

    /** 分页查询 */
    Map<String, Object> selectPage(String name, Integer buildingId, int page, int size);

    Resident findById(Integer residentId);

    Resident findByUserId(Integer userId);

    /** 管理员新增住户（返回包含住户对象和自动生成的用户名） */
    Map<String, Object> add(Resident resident);

    /** 管理员编辑住户 */
    Resident updateByAdmin(Resident resident);

    /** 普通住户编辑个人信息 */
    Resident updateByUser(Resident resident);

    /** 管理员删除住户 */
    boolean deleteById(Integer residentId);

    /** 查询所有住户 */
    List<Resident> findAll();

    /** 管理员修改住户类型（户主/成员），含户主唯一性校验 */
    void changeResidentType(Integer residentId, Integer residentType);
}
