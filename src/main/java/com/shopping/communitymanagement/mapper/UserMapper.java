package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 用户 Mapper
 */
@Mapper
public interface UserMapper {

    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(@Param("username") String username);

    @Select("SELECT * FROM user WHERE user_id = #{userId}")
    User findById(@Param("userId") Integer userId);

    @Insert("INSERT INTO user(username, pwd, real_name, phone, role, status) " +
            "VALUES(#{username}, #{pwd}, #{realName}, #{phone}, #{role}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insert(User user);

    @Update("UPDATE user SET real_name=#{realName}, phone=#{phone} WHERE user_id=#{userId}")
    int update(User user);

    @Update("UPDATE user SET pwd=#{pwd} WHERE user_id=#{userId}")
    int updatePwd(@Param("userId") Integer userId, @Param("pwd") String pwd);

    @Update("UPDATE user SET status=#{status} WHERE user_id=#{userId}")
    int updateStatus(@Param("userId") Integer userId, @Param("status") Integer status);

    @Select("SELECT * FROM user WHERE role = 2")
    List<User> findAllResidents();
}
