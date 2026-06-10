package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.OperateLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 操作日志 Mapper
 */
@Mapper
public interface OperateLogMapper {

    @Insert("INSERT INTO operate_log(admin_id, operate_type, operate_desc, ip) " +
            "VALUES(#{adminId}, #{operateType}, #{operateDesc}, #{ip})")
    @Options(useGeneratedKeys = true, keyProperty = "logId")
    int insert(OperateLog log);

    @Select("SELECT * FROM operate_log ORDER BY operate_time DESC")
    List<OperateLog> findAll();

    /** 分页查询 */
    @Select("SELECT * FROM operate_log ORDER BY operate_time DESC LIMIT #{offset}, #{size}")
    List<OperateLog> selectPage(@Param("offset") int offset, @Param("size") int size);

    /** 总记录数 */
    @Select("SELECT COUNT(*) FROM operate_log")
    int countPage();
}
