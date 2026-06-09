# 任务 04：后端 Service 业务层

## 目标

实现所有业务逻辑层接口与实现类，包含：密码 MD5 加密、登录校验、权限判断、CRUD 业务编排。

## 前置条件

- 任务 03 完成（实体类与 Mapper 层已就绪）

---

## 1. UserService

### 接口 `service/UserService.java`

```java
package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.User;
import java.util.List;

public interface UserService {

    /** 用户注册 */
    User register(User user);

    /** 用户登录，返回完整用户信息，失败返回 null */
    User login(String username, String password);

    /** 根据 ID 查询 */
    User findById(Integer userId);

    /** 修改密码 */
    boolean changePwd(Integer userId, String oldPwd, String newPwd);

    /** 启用/禁用账号 */
    boolean toggleStatus(Integer userId, Integer status);

    /** 查询所有普通住户 */
    List<User> findAllResidents();
}
```

### 实现 `service/impl/UserServiceImpl.java`

```java
package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.common.MD5Util;
import com.shopping.communitymanagement.entity.Building;
import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.entity.User;
import com.shopping.communitymanagement.mapper.BuildingMapper;
import com.shopping.communitymanagement.mapper.ResidentMapper;
import com.shopping.communitymanagement.mapper.UserMapper;
import com.shopping.communitymanagement.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final ResidentMapper residentMapper;
    private final BuildingMapper buildingMapper;

    public UserServiceImpl(UserMapper userMapper, ResidentMapper residentMapper, BuildingMapper buildingMapper) {
        this.userMapper = userMapper;
        this.residentMapper = residentMapper;
        this.buildingMapper = buildingMapper;
    }

    @Override
    @Transactional
    public User register(User user) {
        // 检查用户名是否已存在
        User exist = userMapper.findByUsername(user.getUsername());
        if (exist != null) {
            throw new RuntimeException("用户名已存在");
        }
        // MD5 加密
        user.setPwd(MD5Util.encrypt(user.getPwd()));
        user.setRole(2);      // 默认普通住户
        user.setStatus(1);    // 默认正常状态
        userMapper.insert(user);

        // 自动创建住户记录，注册后无需管理员手动新增
        // 缺失的必填字段（身份证、楼栋、单元、房号）使用待完善占位
        List<Building> buildings = buildingMapper.findAll();
        if (!buildings.isEmpty()) {
            Resident resident = new Resident();
            resident.setUserId(user.getUserId());
            resident.setName(user.getRealName() != null ? user.getRealName() : user.getUsername());
            resident.setPhone(user.getPhone() != null ? user.getPhone() : "");
            resident.setIdCard("待完善");
            resident.setBuildingId(buildings.get(0).getBuildingId());
            resident.setUnit("待分配");
            resident.setRoom("待分配");
            residentMapper.insert(resident);
        }
        return user;
    }

    @Override
    public User login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("账号不存在");
        }
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用，请联系管理员");
        }
        String encryptPwd = MD5Util.encrypt(password);
        if (!encryptPwd.equals(user.getPwd())) {
            throw new RuntimeException("密码错误");
        }
        // 不返回密码
        user.setPwd(null);
        return user;
    }

    @Override
    public User findById(Integer userId) {
        return userMapper.findById(userId);
    }

    @Override
    public boolean changePwd(Integer userId, String oldPwd, String newPwd) {
        User user = userMapper.findById(userId);
        if (!MD5Util.encrypt(oldPwd).equals(user.getPwd())) {
            throw new RuntimeException("原密码错误");
        }
        userMapper.updatePwd(userId, MD5Util.encrypt(newPwd));
        return true;
    }

    @Override
    public boolean toggleStatus(Integer userId, Integer status) {
        userMapper.updateStatus(userId, status);
        return true;
    }

    @Override
    public List<User> findAllResidents() {
        return userMapper.findAllResidents();
    }
}
```

---

## 2. AdminService

### 接口 `service/AdminService.java`

```java
package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.Admin;

public interface AdminService {

    Admin findByUserId(Integer userId);
}
```

### 实现 `service/impl/AdminServiceImpl.java`

```java
package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.Admin;
import com.shopping.communitymanagement.mapper.AdminMapper;
import com.shopping.communitymanagement.service.AdminService;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;

    public AdminServiceImpl(AdminMapper adminMapper) {
        this.adminMapper = adminMapper;
    }

    @Override
    public Admin findByUserId(Integer userId) {
        return adminMapper.findByUserId(userId);
    }
}
```

---

## 3. ResidentService

### 接口 `service/ResidentService.java`

```java
package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.Resident;
import java.util.List;
import java.util.Map;

public interface ResidentService {

    /** 分页查询（返回包含 total 的 Map） */
    Map<String, Object> selectPage(String name, Integer buildingId, int page, int size);

    Resident findById(Integer residentId);

    Resident findByUserId(Integer userId);

    /** 管理员新增住户 */
    Resident add(Resident resident);

    /** 管理员编辑住户（全字段） */
    Resident updateByAdmin(Resident resident);

    /** 普通住户编辑个人信息（仅手机号、紧急联系人） */
    Resident updateByUser(Resident resident);

    /** 管理员删除住户 */
    boolean deleteById(Integer residentId);

    /** 查询所有住户 */
    List<Resident> findAll();
}
```

### 实现 `service/impl/ResidentServiceImpl.java`

```java
package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.Resident;
import com.shopping.communitymanagement.mapper.ResidentMapper;
import com.shopping.communitymanagement.service.ResidentService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ResidentServiceImpl implements ResidentService {

    private final ResidentMapper residentMapper;

    public ResidentServiceImpl(ResidentMapper residentMapper) {
        this.residentMapper = residentMapper;
    }

    @Override
    public Map<String, Object> selectPage(String name, Integer buildingId, int page, int size) {
        int offset = (page - 1) * size;
        List<Resident> list = residentMapper.selectPage(name, buildingId, offset, size);
        int total = residentMapper.countPage(name, buildingId);
        // 脱敏处理：对身份证、手机号做脱敏
        for (Resident r : list) {
            r.setIdCard(desensitizeIdCard(r.getIdCard()));
            r.setPhone(desensitizePhone(r.getPhone()));
        }
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    @Override
    public Resident findById(Integer residentId) {
        return residentMapper.findById(residentId);
    }

    @Override
    public Resident findByUserId(Integer userId) {
        return residentMapper.findByUserId(userId);
    }

    @Override
    public Resident add(Resident resident) {
        residentMapper.insert(resident);
        return resident;
    }

    @Override
    public Resident updateByAdmin(Resident resident) {
        Resident old = residentMapper.findById(resident.getResidentId());
        if (old == null) {
            throw new RuntimeException("住户信息不存在");
        }
        residentMapper.update(resident);
        return resident;
    }

    @Override
    public Resident updateByUser(Resident resident) {
        Resident old = residentMapper.findById(resident.getResidentId());
        if (old == null) {
            throw new RuntimeException("住户信息不存在");
        }
        // 仅允许修改手机号、紧急联系人
        old.setPhone(resident.getPhone());
        old.setEmergency(resident.getEmergency());
        residentMapper.update(old);
        return old;
    }

    @Override
    public boolean deleteById(Integer residentId) {
        residentMapper.deleteById(residentId);
        return true;
    }

    @Override
    public List<Resident> findAll() {
        List<Resident> list = residentMapper.findAll();
        for (Resident r : list) {
            r.setIdCard(desensitizeIdCard(r.getIdCard()));
            r.setPhone(desensitizePhone(r.getPhone()));
        }
        return list;
    }

    // 身份证脱敏：保留前3位和后4位
    private String desensitizeIdCard(String idCard) {
        if (idCard == null || idCard.length() < 8) return idCard;
        return idCard.substring(0, 3) + "****" + idCard.substring(idCard.length() - 4);
    }

    // 手机号脱敏：保留前3位和后4位
    private String desensitizePhone(String phone) {
        if (phone == null || phone.length() < 8) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4);
    }
}
```

---

## 4. BuildingService

### 接口 `service/BuildingService.java`

```java
package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.Building;
import java.util.List;

public interface BuildingService {

    List<Building> findAll();

    List<Building> findAllActive();

    Building findById(Integer buildingId);

    Building add(Building building);

    Building update(Building building);

    boolean deleteById(Integer buildingId);
}
```

### 实现 `service/impl/BuildingServiceImpl.java`

```java
package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.Building;
import com.shopping.communitymanagement.mapper.BuildingMapper;
import com.shopping.communitymanagement.service.BuildingService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BuildingServiceImpl implements BuildingService {

    private final BuildingMapper buildingMapper;

    public BuildingServiceImpl(BuildingMapper buildingMapper) {
        this.buildingMapper = buildingMapper;
    }

    @Override
    public List<Building> findAll() {
        return buildingMapper.findAll();
    }

    @Override
    public List<Building> findAllActive() {
        return buildingMapper.findAllActive();
    }

    @Override
    public Building findById(Integer buildingId) {
        return buildingMapper.findById(buildingId);
    }

    @Override
    public Building add(Building building) {
        building.setStatus(1);
        buildingMapper.insert(building);
        return building;
    }

    @Override
    public Building update(Building building) {
        buildingMapper.update(building);
        return building;
    }

    @Override
    public boolean deleteById(Integer buildingId) {
        buildingMapper.deleteById(buildingId);
        return true;
    }
}
```

---

## 5. FileService

### 接口 `service/FileService.java`

```java
package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.FileEntity;
import java.util.List;

public interface FileService {

    List<FileEntity> findAllActive();

    List<FileEntity> findAll();

    FileEntity findById(Integer fileId);

    FileEntity upload(FileEntity file);

    boolean deleteById(Integer fileId);
}
```

### 实现 `service/impl/FileServiceImpl.java`

```java
package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.FileEntity;
import com.shopping.communitymanagement.mapper.FileMapper;
import com.shopping.communitymanagement.service.FileService;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public boolean deleteById(Integer fileId) {
        // 软删除：将状态设为 0
        fileMapper.updateStatus(fileId, 0);
        return true;
    }
}
```

---

## 6. OperateLogService

### 接口 `service/OperateLogService.java`

```java
package com.shopping.communitymanagement.service;

import com.shopping.communitymanagement.entity.OperateLog;
import java.util.List;

public interface OperateLogService {

    void log(Integer adminId, String operateType, String operateDesc, String ip);

    List<OperateLog> findAll();
}
```

### 实现 `service/impl/OperateLogServiceImpl.java`

```java
package com.shopping.communitymanagement.service.impl;

import com.shopping.communitymanagement.entity.OperateLog;
import com.shopping.communitymanagement.mapper.OperateLogMapper;
import com.shopping.communitymanagement.service.OperateLogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OperateLogServiceImpl implements OperateLogService {

    private final OperateLogMapper operateLogMapper;

    public OperateLogServiceImpl(OperateLogMapper operateLogMapper) {
        this.operateLogMapper = operateLogMapper;
    }

    @Override
    public void log(Integer adminId, String operateType, String operateDesc, String ip) {
        OperateLog log = new OperateLog();
        log.setAdminId(adminId);
        log.setOperateType(operateType);
        log.setOperateDesc(operateDesc);
        log.setIp(ip);
        operateLogMapper.insert(log);
    }

    @Override
    public List<OperateLog> findAll() {
        return operateLogMapper.findAll();
    }
}
```

---

## 7. 验收标准

- [ ] 6 个 Service 接口和实现类全部创建
- [ ] 注册时密码正确执行 MD5 加密
- [ ] 登录时密码校验逻辑正确（明文加密后与密文比对）
- [ ] 禁用账号无法登录
- [ ] 住户信息分页查询返回脱敏后的身份证和手机号
- [ ] 普通住户仅能修改手机号和紧急联系人
- [ ] `mvn clean compile` 通过
