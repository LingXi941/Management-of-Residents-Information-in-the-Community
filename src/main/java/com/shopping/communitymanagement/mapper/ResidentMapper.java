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
            "building_id, unit, room, check_time, resident_type, remark) " +
            "VALUES(#{userId}, #{name}, #{gender}, #{idCard}, #{phone}, #{emergency}, " +
            "#{buildingId}, #{unit}, #{room}, #{checkTime}, #{residentType}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "residentId")
    int insert(Resident resident);

    @Update("UPDATE resident SET name=#{name}, gender=#{gender}, id_card=#{idCard}, " +
            "phone=#{phone}, emergency=#{emergency}, building_id=#{buildingId}, " +
            "unit=#{unit}, room=#{room}, check_time=#{checkTime}, resident_type=#{residentType}, remark=#{remark} " +
            "WHERE resident_id=#{residentId}")
    int update(Resident resident);

    /** 物理删除住户记录（级联删除缴费记录和用户账号） */
    @Delete("DELETE FROM resident WHERE resident_id = #{residentId}")
    int deleteById(@Param("residentId") Integer residentId);

    @Select("SELECT * FROM resident")
    List<Resident> findAll();

    /** 查询某房间是否已有户主（排除已删除记录） */
    @Select("SELECT * FROM resident WHERE building_id = #{buildingId} AND unit = #{unit} " +
            "AND room = #{room} AND resident_type = 1 AND name != '已迁出'")
    Resident findHouseholderByRoom(@Param("buildingId") Integer buildingId,
                                    @Param("unit") String unit,
                                    @Param("room") String room);

    /** 查询某房间所有住户（用于账单发送） */
    @Select("SELECT * FROM resident WHERE building_id = #{buildingId} AND unit = #{unit} " +
            "AND room = #{room}")
    List<Resident> findByRoom(@Param("buildingId") Integer buildingId,
                               @Param("unit") String unit,
                               @Param("room") String room);

    /** 更新住户类型 */
    @Update("UPDATE resident SET resident_type = #{residentType} WHERE resident_id = #{residentId}")
    int updateResidentType(@Param("residentId") Integer residentId, @Param("residentType") Integer residentType);

    /** 回填关联的用户ID（管理员手动新增后自动绑定账号） */
    @Update("UPDATE resident SET user_id = #{userId} WHERE resident_id = #{residentId}")
    int updateUserId(@Param("residentId") Integer residentId, @Param("userId") Integer userId);
}
