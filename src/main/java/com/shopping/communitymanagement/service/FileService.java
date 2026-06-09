package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.FileEntity;
import java.util.List;

/**
 * 文件/公告服务接口
 */
public interface FileService {

    List<FileEntity> findAllActive();

    List<FileEntity> findAll();

    FileEntity findById(Integer fileId);

    /** 上传文件或发布公告 */
    FileEntity upload(FileEntity file);

    /** 编辑公告（标题和正文） */
    FileEntity update(FileEntity file);

    /** 下架公告/文件（软删除） */
    boolean deleteById(Integer fileId);
}
