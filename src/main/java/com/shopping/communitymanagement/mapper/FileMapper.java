package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.FileEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 文件/公告 Mapper
 */
@Mapper
public interface FileMapper {

    @Select("SELECT * FROM file WHERE status = 1 ORDER BY upload_time DESC")
    List<FileEntity> findAllActive();

    @Select("SELECT * FROM file ORDER BY upload_time DESC")
    List<FileEntity> findAll();

    @Select("SELECT * FROM file WHERE file_id = #{fileId}")
    FileEntity findById(@Param("fileId") Integer fileId);

    @Insert("INSERT INTO file(file_name, content, file_path, upload_user, status) " +
            "VALUES(#{fileName}, #{content}, #{filePath}, #{uploadUser}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "fileId")
    int insert(FileEntity file);

    @Update("UPDATE file SET file_name=#{fileName}, content=#{content} " +
            "WHERE file_id=#{fileId}")
    int update(FileEntity file);

    @Update("UPDATE file SET status=#{status} WHERE file_id=#{fileId}")
    int updateStatus(@Param("fileId") Integer fileId, @Param("status") Integer status);

    @Delete("DELETE FROM file WHERE file_id=#{fileId}")
    int deleteById(@Param("fileId") Integer fileId);

    /** 按上传用户ID删除所有文件/公告 */
    @Delete("DELETE FROM file WHERE upload_user = #{userId}")
    int deleteByUploadUser(@Param("userId") Integer userId);
}
