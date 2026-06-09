package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.FileEntity;
import com.shopping.communitymanagement.mapper.FileMapper;
import com.shopping.communitymanagement.service.FileService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文件/公告服务实现
 */
@Service
public class FileServiceImpl implements FileService {

    private final FileMapper fileMapper;

    public FileServiceImpl(FileMapper fileMapper) {
        this.fileMapper = fileMapper;
    }

    @Override
    public List<FileEntity> findAllActive() {
        return fileMapper.findAllActive();
    }

    @Override
    public List<FileEntity> findAll() {
        return fileMapper.findAll();
    }

    @Override
    public FileEntity findById(Integer fileId) {
        return fileMapper.findById(fileId);
    }

    @Override
    public FileEntity upload(FileEntity file) {
        file.setStatus(1);
        fileMapper.insert(file);
        return file;
    }

    @Override
    public FileEntity update(FileEntity file) {
        fileMapper.update(file);
        return file;
    }

    @Override
    public boolean deleteById(Integer fileId) {
        fileMapper.updateStatus(fileId, 0);
        return true;
    }
}
