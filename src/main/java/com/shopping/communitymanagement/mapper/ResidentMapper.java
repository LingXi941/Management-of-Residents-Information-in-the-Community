package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.Resident;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 住户信息 Mapper
 */
@Mapper
public interface ResidentMapper {

    List<Resident> selectPage(@Param("name") String name,
                              @Param("buildingId") Integer buildingId,
                              @Param("offset") int offset,
                              @Param("size") int size);

    int countPage(@Param("name") String name,
                  @Param("buildingId") Integer buildingId);

    @Select("SELECT * FROM resident WHERE resident_id = #{residentId}")
    Resident findById(@Param("residentId") Integer residentId);

    @Select("SELECT * FROM resident WHERE user_id = #{userId}")
    Resident findByUserId(@Param("userId") Integer userId);

    @Insert("INSERT INTO resident(user_id, name, gender, id_card, phone, emergency, " +
            "building_id, unit, room, check_time, remark) " +
            "VALUES(#{userId}, #{name}, #{gender}, #{idCard}, #{phone}, #{emergency}, " +
            "#{buildingId}, #{unit}, #{room}, #{checkTime}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "residentId")
    int insert(Resident resident);

    @Update("UPDATE resident SET name=#{name}, gender=#{gender}, id_card=#{idCard}, " +
            "phone=#{phone}, emergency=#{emergency}, building_id=#{buildingId}, " +
            "unit=#{unit}, room=#{room}, check_time=#{checkTime}, remark=#{remark} " +
            "WHERE resident_id=#{residentId}")
    int update(Resident resident);

    @Delete("DELETE FROM resident WHERE resident_id=#{residentId}")
    int deleteById(@Param("residentId") Integer residentId);

    @Select("SELECT * FROM resident")
    List<Resident> findAll();
}
