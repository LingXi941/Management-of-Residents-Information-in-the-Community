package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.FileEntity;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.mapper.AdminMapper;
import com.shopping.communitymanagement.service.FileService;
import com.shopping.communitymanagement.service.OperateLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 文件/公告控制器
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    private final FileService fileService;
    private final OperateLogService operateLogService;
    private final AdminMapper adminMapper;

    public FileController(FileService fileService, OperateLogService operateLogService, AdminMapper adminMapper) {
        this.fileService = fileService;
        this.operateLogService = operateLogService;
        this.adminMapper = adminMapper;
    }

    /** 查询所有公告/文件 */
    @GetMapping("/list")
    public Result<List<FileEntity>> list() {
        return Result.ok(fileService.findAllActive());
    }

    /** 管理员发布公告或上传文件（标题+正文，附件可选） */
    @PostMapping("/upload")
    public Result<?> upload(@RequestParam(value = "file", required = false) MultipartFile multipartFile,
                            @RequestParam(value = "fileName", required = false) String fileName,
                            @RequestParam(value = "content", required = false) String content,
                            HttpSession session) throws IOException {
        checkAdmin(session);
        User user = (User) session.getAttribute("user");

        FileEntity entity = new FileEntity();

        // 如果有文件上传
        if (multipartFile != null && !multipartFile.isEmpty()) {
            String originalName = multipartFile.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }
            String newFileName = UUID.randomUUID().toString() + ext;
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            File dest = new File(uploadPath.toFile(), newFileName);
            multipartFile.transferTo(dest);
            entity.setFilePath(newFileName);
            // 文件名优先用上传文件原名，或用传入的标题
            entity.setFileName(fileName != null && !fileName.isEmpty() ? fileName : originalName);
        } else {
            // 纯文字公告，无附件
            entity.setFileName(fileName != null ? fileName : "未命名公告");
        }

        entity.setContent(content);
        entity.setUploadUser(user.getUserId());
        entity.setUploadTime(LocalDateTime.now());
        fileService.upload(entity);
        logAction(session, "发布公告", "发布公告：「" + entity.getFileName() + "」");
        return Result.ok("发布成功", null);
    }

    /** 管理员编辑公告（标题和正文） */
    @PostMapping("/update")
    public Result<?> update(@RequestBody FileEntity fileEntity, HttpSession session) {
        checkAdmin(session);
        FileEntity exist = fileService.findById(fileEntity.getFileId());
        if (exist == null) {
            return Result.fail("公告不存在");
        }
        exist.setFileName(fileEntity.getFileName());
        exist.setContent(fileEntity.getContent());
        fileService.update(exist);
        logAction(session, "编辑公告", "编辑公告：「" + exist.getFileName() + "」");
        return Result.ok("编辑成功", null);
    }

    /** 下载文件 */
    @GetMapping("/download")
    public ResponseEntity<Resource> download(@RequestParam Integer fileId) throws IOException {
        FileEntity entity = fileService.findById(fileId);
        if (entity == null) {
            return ResponseEntity.notFound().build();
        }
        Path filePath = Paths.get(uploadDir).resolve(entity.getFilePath());
        Resource resource = new FileSystemResource(filePath);
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        String encodedName = URLEncoder.encode(entity.getFileName(), StandardCharsets.UTF_8)
                .replace("+", "%20");
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedName)
                .body(resource);
    }

    /** 管理员删除文件 */
    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Integer fileId, HttpSession session) {
        checkAdmin(session);
        fileService.deleteById(fileId);
        logAction(session, "删除公告", "删除公告ID：" + fileId);
        return Result.ok("删除成功", null);
    }

    private void checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) throw new RuntimeException("未登录");
        if (user.getRole() != 1) throw new RuntimeException("无管理员权限");
    }

    /** 记录操作日志 */
    private void logAction(HttpSession session, String type, String desc) {
        try {
            User user = (User) session.getAttribute("user");
            if (user == null) return;
            var admin = adminMapper.findByUserId(user.getUserId());
            int adminId = admin != null ? admin.getAdminId() : 0;
            operateLogService.log(adminId, type, desc, "127.0.0.1");
        } catch (Exception ignored) {}
    }
}
