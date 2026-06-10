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

    @Select("SELECT * FROM user WHERE phone = #{phone}")
    User findByPhone(@Param("phone") String phone);

    @Select("SELECT * FROM user WHERE real_name = #{realName}")
    User findByRealName(@Param("realName") String realName);

    @Select("SELECT * FROM user WHERE user_id = #{userId}")
    User findById(@Param("userId") Integer userId);

    @Insert("INSERT INTO user(username, pwd, real_name, phone, role, status, approval_status) " +
            "VALUES(#{username}, #{pwd}, #{realName}, #{phone}, #{role}, #{status}, #{approvalStatus})")
    @Options(useGeneratedKeys = true, keyProperty = "userId")
    int insert(User user);

    @Update("UPDATE user SET real_name=#{realName}, phone=#{phone} WHERE user_id=#{userId}")
    int update(User user);

    @Update("UPDATE user SET pwd=#{pwd} WHERE user_id=#{userId}")
    int updatePwd(@Param("userId") Integer userId, @Param("pwd") String pwd);

    @Update("UPDATE user SET status=#{status} WHERE user_id=#{userId}")
    int updateStatus(@Param("userId") Integer userId, @Param("status") Integer status);

    @Select("SELECT u.user_id, u.username, u.real_name, u.phone, u.status, u.create_time, " +
            "r.resident_type, r.resident_id FROM resident r " +
            "LEFT JOIN user u ON r.user_id = u.user_id ORDER BY r.resident_id")
    List<User> findAllResidents();

    /** 查询待审批的管理员注册（含审批人姓名） */
    @Select("SELECT u.*, a.real_name AS approved_by_name FROM user u " +
            "LEFT JOIN user a ON u.approved_by = a.user_id " +
            "WHERE u.role = 1 AND u.approval_status = 0 ORDER BY u.create_time")
    List<User> findPendingAdmins();

    /** 查询所有管理员（含审批人姓名，按状态排序） */
    @Select("SELECT u.*, a.real_name AS approved_by_name FROM user u " +
            "LEFT JOIN user a ON u.approved_by = a.user_id " +
            "WHERE u.role = 1 ORDER BY u.approval_status ASC, u.create_time DESC")
    List<User> findAllAdmins();

    /** 审批管理员（通过/拒绝，记录审批人+时间） */
    @Update("UPDATE user SET approval_status = #{approvalStatus}, " +
            "approved_by = #{approvedBy}, approve_time = NOW() WHERE user_id = #{userId}")
    int updateApprovalStatus(@Param("userId") Integer userId,
                              @Param("approvalStatus") Integer approvalStatus,
                              @Param("approvedBy") Integer approvedBy);

    /** 物理删除用户 */
    @Delete("DELETE FROM user WHERE user_id = #{userId}")
    int deleteById(@Param("userId") Integer userId);
}
