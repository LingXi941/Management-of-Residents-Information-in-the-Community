# 任务 05：后端 Controller 控制层

## 目标

实现所有 RESTful API 控制器，包括：用户注册登录、住户信息 CRUD、楼栋管理、文件上传下载、操作日志查询。

## 前置条件

- 任务 04 完成（Service 层已就绪）

---

## API 接口总览

| 接口路径 | 方法 | 说明 | AJAX 方式（前端） |
|---|---|---|---|
| /api/user/register | POST | 用户注册 | jQuery.ajax |
| /api/user/login | POST | 用户登录 | jQuery.ajax |
| /api/user/changePwd | POST | 修改密码 | jQuery.ajax |
| /api/user/list | GET | 查询所有住户账号（管理员） | fetch |
| /api/user/toggleStatus | POST | 启用/禁用账号（管理员） | jQuery.ajax |
| /api/resident/page | GET | 住户分页查询 | fetch |
| /api/resident/detail | GET | 住户详情 | XMLHttpRequest |
| /api/resident/myInfo | GET | 当前用户住户信息 | XMLHttpRequest |
| /api/resident/add | POST | 新增住户（管理员） | jQuery.ajax |
| /api/resident/update | POST | 编辑住户（管理员） | jQuery.ajax |
| /api/resident/updateMyInfo | POST | 编辑个人信息（住户） | jQuery.ajax |
| /api/resident/delete | POST | 删除住户（管理员） | jQuery.ajax |
| /api/building/list | GET | 查询所有楼栋 | XMLHttpRequest |
| /api/building/add | POST | 新增楼栋（管理员） | jQuery.ajax |
| /api/building/update | POST | 编辑楼栋（管理员） | jQuery.ajax |
| /api/building/delete | POST | 删除楼栋（管理员） | jQuery.ajax |
| /api/file/list | GET | 查询文件列表 | fetch |
| /api/file/upload | POST | 上传文件（管理员） | jQuery.ajax |
| /api/file/download | GET | 下载文件 | fetch |
| /api/file/delete | POST | 删除文件（管理员） | jQuery.ajax |
| /api/log/list | GET | 查询操作日志（管理员） | fetch |

---

## 1. UserController

```java
package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 用户注册 */
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        userService.register(user);
        return Result.ok("注册成功", null);
    }

    /** 用户登录 */
    @PostMapping("/login")
    public Result<User> login(@RequestBody User user, HttpSession session) {
        User loginUser = userService.login(user.getUsername(), user.getPwd());
        session.setAttribute("user", loginUser);
        return Result.ok("登录成功", loginUser);
    }

    /** 退出登录 */
    @PostMapping("/logout")
    public Result<?> logout(HttpSession session) {
        session.removeAttribute("user");
        return Result.ok("已退出", null);
    }

    /** 获取当前登录用户 */
    @GetMapping("/current")
    public Result<User> current(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return Result.fail(401, "未登录");
        }
        return Result.ok(user);
    }

    /** 修改密码 */
    @PostMapping("/changePwd")
    public Result<?> changePwd(@RequestParam String oldPwd,
                               @RequestParam String newPwd,
                               HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        userService.changePwd(user.getUserId(), oldPwd, newPwd);
        return Result.ok("密码修改成功", null);
    }

    /** 管理员 - 查询所有住户账号 */
    @GetMapping("/list")
    public Result<List<User>> list(HttpSession session) {
        checkAdmin(session);
        List<User> list = userService.findAllResidents();
        return Result.ok(list);
    }

    /** 管理员 - 启用/禁用账号 */
    @PostMapping("/toggleStatus")
    public Result<?> toggleStatus(@RequestParam Integer userId,
                                  @RequestParam Integer status,
                                  HttpSession session) {
        checkAdmin(session);
        userService.toggleStatus(userId, status);
        return Result.ok("操作成功", null);
    }

    /** 检查是否为管理员 */
    private void checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            throw new RuntimeException("未登录");
        }
        if (user.getRole() != 1) {
            throw new RuntimeException("无管理员权限");
        }
    }
}
```

---

## 2. ResidentController

```java
package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.service.ResidentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/resident")
public class ResidentController {

    private final ResidentService residentService;

    public ResidentController(ResidentService residentService) {
        this.residentService = residentService;
    }

    /** 分页查询（使用 fetch） */
    @GetMapping("/page")
    public Result<Map<String, Object>> page(@RequestParam(required = false) String name,
                                            @RequestParam(required = false) Integer buildingId,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        Map<String, Object> result = residentService.selectPage(name, buildingId, page, size);
        return Result.ok(result);
    }

    /** 查询住户详情 */
    @GetMapping("/detail")
    public Result<Resident> detail(@RequestParam Integer residentId) {
        return Result.ok(residentService.findById(residentId));
    }

    /** 当前登录用户查看自己的住户信息（XMLHttpRequest） */
    @GetMapping("/myInfo")
    public Result<Resident> myInfo(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        Resident resident = residentService.findByUserId(user.getUserId());
        return Result.ok(resident);
    }

    /** 管理员新增住户 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Resident resident, HttpSession session) {
        checkAdmin(session);
        residentService.add(resident);
        return Result.ok("新增成功", null);
    }

    /** 管理员编辑住户 */
    @PostMapping("/update")
    public Result<?> update(@RequestBody Resident resident, HttpSession session) {
        checkAdmin(session);
        residentService.updateByAdmin(resident);
        return Result.ok("修改成功", null);
    }

    /** 普通住户编辑个人信息 */
    @PostMapping("/updateMyInfo")
    public Result<?> updateMyInfo(@RequestBody Resident resident, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return Result.fail(401, "未登录");
        Resident myInfo = residentService.findByUserId(user.getUserId());
        if (myInfo == null) return Result.fail("未找到住户信息");
        resident.setResidentId(myInfo.getResidentId());
        residentService.updateByUser(resident);
        return Result.ok("修改成功", null);
    }

    /** 管理员删除住户 */
    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Integer residentId, HttpSession session) {
        checkAdmin(session);
        residentService.deleteById(residentId);
        return Result.ok("删除成功", null);
    }

    private void checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) throw new RuntimeException("未登录");
        if (user.getRole() != 1) throw new RuntimeException("无管理员权限");
    }
}
```

---

## 3. BuildingController

```java
package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.Building;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.service.BuildingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/building")
public class BuildingController {

    private final BuildingService buildingService;

    public BuildingController(BuildingService buildingService) {
        this.buildingService = buildingService;
    }

    /** 查询所有楼栋（公开接口，XMLHttpRequest） */
    @GetMapping("/list")
    public Result<List<Building>> list() {
        return Result.ok(buildingService.findAllActive());
    }

    /** 管理员新增楼栋 */
    @PostMapping("/add")
    public Result<?> add(@RequestBody Building building, HttpSession session) {
        checkAdmin(session);
        buildingService.add(building);
        return Result.ok("新增成功", null);
    }

    /** 管理员编辑楼栋 */
    @PostMapping("/update")
    public Result<?> update(@RequestBody Building building, HttpSession session) {
        checkAdmin(session);
        buildingService.update(building);
        return Result.ok("修改成功", null);
    }

    /** 管理员删除楼栋 */
    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Integer buildingId, HttpSession session) {
        checkAdmin(session);
        buildingService.deleteById(buildingId);
        return Result.ok("删除成功", null);
    }

    private void checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) throw new RuntimeException("未登录");
        if (user.getRole() != 1) throw new RuntimeException("无管理员权限");
    }
}
```

---

## 4. FileController

```java
package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.FileEntity;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.service.FileService;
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

@RestController
@RequestMapping("/api/file")
public class FileController {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    /** 查询所有文件（fetch） */
    @GetMapping("/list")
    public Result<List<FileEntity>> list() {
        return Result.ok(fileService.findAllActive());
    }

    /** 管理员上传文件 */
    @PostMapping("/upload")
    public Result<?> upload(@RequestParam("file") MultipartFile multipartFile,
                            HttpSession session) throws IOException {
        checkAdmin(session);
        User user = (User) session.getAttribute("user");
        // 生成唯一文件名
        String originalName = multipartFile.getOriginalFilename();
        String ext = originalName.substring(originalName.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + ext;
        // 创建上传目录
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        // 保存文件
        File dest = new File(uploadPath.toFile(), newFileName);
        multipartFile.transferTo(dest);
        // 保存数据库记录
        FileEntity entity = new FileEntity();
        entity.setFileName(originalName);
        entity.setFilePath(newFileName);
        entity.setUploadUser(user.getUserId());
        entity.setUploadTime(LocalDateTime.now());
        fileService.upload(entity);
        return Result.ok("上传成功", null);
    }

    /** 下载文件（fetch） */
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
        return Result.ok("删除成功", null);
    }

    private void checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) throw new RuntimeException("未登录");
        if (user.getRole() != 1) throw new RuntimeException("无管理员权限");
    }
}
```

---

## 5. LogController

```java
package com.shopping.communitymanagement.controller;

import com.shopping.communitymanagement.common.Result;
import com.shopping.communitymanagement.entity.OperateLog;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.service.OperateLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/log")
public class LogController {

    private final OperateLogService operateLogService;

    public LogController(OperateLogService operateLogService) {
        this.operateLogService = operateLogService;
    }

    /** 管理员查询操作日志（fetch） */
    @GetMapping("/list")
    public Result<List<OperateLog>> list(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != 1) {
            return Result.fail(403, "无权限");
        }
        return Result.ok(operateLogService.findAll());
    }
}
```

---

## 6. 验收标准

- [ ] 5 个 Controller 全部创建
- [ ] 所有 API 路径、请求方法正确
- [ ] 管理员接口均有权限校验 `checkAdmin`
- [ ] 文件上传/下载路径可配置（`file.upload-dir`）
- [ ] Session 登录状态管理正确
- [ ] `mvn clean compile` 通过
- [ ] 项目启动后可用 Postman 逐一测试 API 接口
