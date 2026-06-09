package com.shopping.communitymanagement.entity;

import java.time.LocalDateTime;

/**
 * 文件/公告实体类（避免与 java.io.File 冲突，命名为 FileEntity）
 */
public class FileEntity {
    private Integer fileId;
    private String fileName;
    private String content;
    private String filePath;
    private Integer uploadUser;
    private LocalDateTime uploadTime;
    private Integer status;

    public FileEntity() {}

    public Integer getFileId() { return fileId; }
    public void setFileId(Integer fileId) { this.fileId = fileId; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public Integer getUploadUser() { return uploadUser; }
    public void setUploadUser(Integer uploadUser) { this.uploadUser = uploadUser; }
    public LocalDateTime getUploadTime() { return uploadTime; }
    public void setUploadTime(LocalDateTime uploadTime) { this.uploadTime = uploadTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
