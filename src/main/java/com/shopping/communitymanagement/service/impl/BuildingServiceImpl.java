package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.Building;
import com.shopping.communitymanagement.mapper.BuildingMapper;
import com.shopping.communitymanagement.service.BuildingService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 楼栋服务实现
 */
@Service
public class BuildingServiceImpl implements BuildingService {

    private final BuildingMapper buildingMapper;

    public BuildingServiceImpl(BuildingMapper buildingMapper) {
        this.buildingMapper = buildingMapper;
    }

    @Override
    public List<Building> findAll() {
        return buildingMapper.findAll();
    }

    @Override
    public List<Building> findAllActive(boolean asc) {
        List<Building> list = buildingMapper.findAllActive();
        if (!asc) {
            List<Building> reversed = new ArrayList<>(list);
            Collections.reverse(reversed);
            return reversed;
        }
        return list;
    }

    @Override
    public Building findById(Integer buildingId) {
        return buildingMapper.findById(buildingId);
    }

    @Override
    public Building add(Building building) {
        // 楼栋名称唯一性校验
        Building exist = buildingMapper.findByName(building.getBuildingName());
        if (exist != null) {
            throw new RuntimeException("楼栋名称「" + building.getBuildingName() + "」已存在，请使用其他名称");
        }
        building.setStatus(1);
        buildingMapper.insert(building);
        return building;
    }

    @Override
    public Building update(Building building) {
        // 楼栋名称唯一性校验（排除自身）
        Building exist = buildingMapper.findByName(building.getBuildingName());
        if (exist != null && !exist.getBuildingId().equals(building.getBuildingId())) {
            throw new RuntimeException("楼栋名称「" + building.getBuildingName() + "」已被其他楼栋使用");
        }
        buildingMapper.update(building);
        return building;
    }

    @Override
    public boolean deleteById(Integer buildingId) {
        buildingMapper.deleteById(buildingId);
        return true;
    }

    @Override
    public boolean isNameExists(String buildingName, Integer excludeId) {
        Building exist = buildingMapper.findByName(buildingName);
        if (exist == null) return false;
        if (excludeId != null && exist.getBuildingId().equals(excludeId)) return false;
        return true;
    }
}
