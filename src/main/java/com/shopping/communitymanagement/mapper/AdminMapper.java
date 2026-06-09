package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.Admin;
import org.apache.ibatis.annotations.*;

/**
 * 管理员 Mapper
 */
@Mapper
public interface AdminMapper {

    @Select("SELECT * FROM admin WHERE user_id = #{userId}")
    Admin findByUserId(@Param("userId") Integer userId);

    @Insert("INSERT INTO admin(user_id, name, phone) VALUES(#{userId}, #{name}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "adminId")
    int insert(Admin admin);
}
