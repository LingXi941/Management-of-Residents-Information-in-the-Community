package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.Building;
import java.util.List;

/**
 * 楼栋服务接口
 */
public interface BuildingService {

    List<Building> findAll();

    List<Building> findAllActive(boolean asc);

    Building findById(Integer buildingId);

    Building add(Building building);

    Building update(Building building);

    boolean deleteById(Integer buildingId);

    /** 检查楼栋名称是否已存在（用于唯一性校验） */
    boolean isNameExists(String buildingName, Integer excludeId);
}
