package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.Building;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 楼栋 Mapper
 */
@Mapper
public interface BuildingMapper {

    @Select("SELECT * FROM building ORDER BY CAST(REPLACE(building_name, '栋', '') AS UNSIGNED)")
    List<Building> findAll();

    @Select("SELECT * FROM building WHERE status = 1 ORDER BY CAST(REPLACE(building_name, '栋', '') AS UNSIGNED)")
    List<Building> findAllActive();

    @Select("SELECT * FROM building WHERE building_id = #{buildingId}")
    Building findById(@Param("buildingId") Integer buildingId);

    @Select("SELECT * FROM building WHERE building_name = #{buildingName}")
    Building findByName(@Param("buildingName") String buildingName);

    @Insert("INSERT INTO building(building_name, address, status) VALUES(#{buildingName}, #{address}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "buildingId")
    int insert(Building building);

    @Update("UPDATE building SET building_name=#{buildingName}, address=#{address}, status=#{status} " +
            "WHERE building_id=#{buildingId}")
    int update(Building building);

    @Delete("DELETE FROM building WHERE building_id=#{buildingId}")
    int deleteById(@Param("buildingId") Integer buildingId);
}
