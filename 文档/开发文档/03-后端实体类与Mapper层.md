# 任务 03：后端实体类与 Mapper 层

## 目标

创建 6 张表对应的实体类（Entity）和 MyBatis Mapper 接口及 XML 映射文件。

## 前置条件

- 任务 02 完成（项目基础搭建完毕）

---

## 1. 实体类（entity/）

### 1.1 User.java

```java
package com.shopping.communitymanagement.entity;

import java.time.LocalDateTime;

public class User {
    private Integer userId;
    private String username;
    private String pwd;
    private String realName;
    private String phone;
    private Integer role;       // 1-管理员 2-普通住户
    private Integer status;     // 0-禁用 1-正常
    private LocalDateTime createTime;

    // 无参构造
    public User() {}

    // getter / setter（全部手动生成，不使用 Lombok）
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPwd() { return pwd; }
    public void setPwd(String pwd) { this.pwd = pwd; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
```

### 1.2 Admin.java

```java
package com.shopping.communitymanagement.entity;

import java.time.LocalDateTime;

public class Admin {
    private Integer adminId;
    private Integer userId;
    private String name;
    private String phone;
    private LocalDateTime createTime;

    public Admin() {}

    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
```

### 1.3 Resident.java

```java
package com.shopping.communitymanagement.entity;

import java.time.LocalDate;

public class Resident {
    private Integer residentId;
    private Integer userId;
    private String name;
    private String gender;
    private String idCard;
    private String phone;
    private String emergency;
    private Integer buildingId;
    private String unit;
    private String room;
    private LocalDate checkTime;
    private String remark;

    // 关联字段（非数据库字段，用于列表展示）
    private String buildingName;

    public Resident() {}

    public Integer getResidentId() { return residentId; }
    public void setResidentId(Integer residentId) { this.residentId = residentId; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmergency() { return emergency; }
    public void setEmergency(String emergency) { this.emergency = emergency; }
    public Integer getBuildingId() { return buildingId; }
    public void setBuildingId(Integer buildingId) { this.buildingId = buildingId; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public String getRoom() { return room; }
    public void setRoom(String room) { this.room = room; }
    public LocalDate getCheckTime() { return checkTime; }
    public void setCheckTime(LocalDate checkTime) { this.checkTime = checkTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }
}
```

### 1.4 Building.java

```java
package com.shopping.communitymanagement.entity;

public class Building {
    private Integer buildingId;
    private String buildingName;
    private String address;
    private Integer status;     // 0-停用 1-正常

    public Building() {}

    public Integer getBuildingId() { return buildingId; }
    public void setBuildingId(Integer buildingId) { this.buildingId = buildingId; }
    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
```

### 1.5 FileEntity.java

> 注意：类名用 `FileEntity` 避免与 `java.io.File` 冲突。

```java
package com.shopping.communitymanagement.entity;

import java.time.LocalDateTime;

public class FileEntity {
    private Integer fileId;
    private String fileName;
    private String filePath;
    private Integer uploadUser;
    private LocalDateTime uploadTime;
    private Integer status;     // 0-下架 1-正常

    public FileEntity() {}

    public Integer getFileId() { return fileId; }
    public void setFileId(Integer fileId) { this.fileId = fileId; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
    public Integer getUploadUser() { return uploadUser; }
    public void setUploadUser(Integer uploadUser) { this.uploadUser = uploadUser; }
    public LocalDateTime getUploadTime() { return uploadTime; }
    public void setUploadTime(LocalDateTime uploadTime) { this.uploadTime = uploadTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}
```

### 1.6 OperateLog.java

```java
package com.shopping.communitymanagement.entity;

import java.time.LocalDateTime;

public class OperateLog {
    private Integer logId;
    private Integer adminId;
    private String operateType;
    private String operateDesc;
    private LocalDateTime operateTime;
    private String ip;

    public OperateLog() {}

    public Integer getLogId() { return logId; }
    public void setLogId(Integer logId) { this.logId = logId; }
    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public String getOperateType() { return operateType; }
    public void setOperateType(String operateType) { this.operateType = operateType; }
    public String getOperateDesc() { return operateDesc; }
    public void setOperateDesc(String operateDesc) { this.operateDesc = operateDesc; }
    public LocalDateTime getOperateTime() { return operateTime; }
    public void setOperateTime(LocalDateTime operateTime) { this.operateTime = operateTime; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
}
```

---

## 2. Mapper 接口（mapper/）

> 使用 `@Mapper` 注解。复杂查询（多表联查、分页）使用 XML 方式，简单 CRUD 可直接在接口中使用注解。

### 2.1 UserMapper.java

```java
package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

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
```

### 2.2 AdminMapper.java

```java
package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.Admin;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AdminMapper {

    @Select("SELECT * FROM admin WHERE user_id = #{userId}")
    Admin findByUserId(@Param("userId") Integer userId);

    @Insert("INSERT INTO admin(user_id, name, phone) VALUES(#{userId}, #{name}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "adminId")
    int insert(Admin admin);
}
```

### 2.3 ResidentMapper.java

```java
package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.Resident;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ResidentMapper {

    // 分页查询 - 使用 XML
    List<Resident> selectPage(@Param("name") String name,
                              @Param("buildingId") Integer buildingId,
                              @Param("offset") int offset,
                              @Param("size") int size);

    // 分页计数 - 使用 XML
    int countPage(@Param("name") String name,
                  @Param("buildingId") Integer buildingId);

    @Select("SELECT * FROM resident WHERE resident_id = #{residentId}")
    Resident findById(@Param("residentId") Integer residentId);

    @Select("SELECT * FROM resident WHERE user_id = #{userId}")
    Resident findByUserId(@Param("userId") Integer userId);

    @Insert("INSERT INTO resident(user_id, name, gender, id_card, phone, emergency, building_id, unit, room, check_time, remark) " +
            "VALUES(#{userId}, #{name}, #{gender}, #{idCard}, #{phone}, #{emergency}, #{buildingId}, #{unit}, #{room}, #{checkTime}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "residentId")
    int insert(Resident resident);

    @Update("UPDATE resident SET name=#{name}, gender=#{gender}, id_card=#{idCard}, " +
            "phone=#{phone}, emergency=#{emergency}, building_id=#{buildingId}, " +
            "unit=#{unit}, room=#{room}, check_time=#{checkTime}, remark=#{remark} " +
            "WHERE resident_id=#{residentId}")
    int update(Resident resident);

    @Delete("DELETE FROM resident WHERE resident_id=#{residentId}")
    int deleteById(@Param("residentId") Integer residentId);

    @Select("SELECT * FROM resident")
    List<Resident> findAll();
}
```

### 2.4 BuildingMapper.java

```java
package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.Building;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BuildingMapper {

    @Select("SELECT * FROM building ORDER BY building_id")
    List<Building> findAll();

    @Select("SELECT * FROM building WHERE status = 1 ORDER BY building_id")
    List<Building> findAllActive();

    @Select("SELECT * FROM building WHERE building_id = #{buildingId}")
    Building findById(@Param("buildingId") Integer buildingId);

    @Insert("INSERT INTO building(building_name, address, status) VALUES(#{buildingName}, #{address}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "buildingId")
    int insert(Building building);

    @Update("UPDATE building SET building_name=#{buildingName}, address=#{address}, status=#{status} WHERE building_id=#{buildingId}")
    int update(Building building);

    @Delete("DELETE FROM building WHERE building_id=#{buildingId}")
    int deleteById(@Param("buildingId") Integer buildingId);
}
```

### 2.5 FileMapper.java

```java
package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.FileEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FileMapper {

    @Select("SELECT * FROM file WHERE status = 1 ORDER BY upload_time DESC")
    List<FileEntity> findAllActive();

    @Select("SELECT * FROM file ORDER BY upload_time DESC")
    List<FileEntity> findAll();

    @Select("SELECT * FROM file WHERE file_id = #{fileId}")
    FileEntity findById(@Param("fileId") Integer fileId);

    @Insert("INSERT INTO file(file_name, file_path, upload_user, status) " +
            "VALUES(#{fileName}, #{filePath}, #{uploadUser}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "fileId")
    int insert(FileEntity file);

    @Update("UPDATE file SET status=#{status} WHERE file_id=#{fileId}")
    int updateStatus(@Param("fileId") Integer fileId, @Param("status") Integer status);

    @Delete("DELETE FROM file WHERE file_id=#{fileId}")
    int deleteById(@Param("fileId") Integer fileId);
}
```

### 2.6 OperateLogMapper.java

```java
package com.shopping.communitymanagement.mapper;

import com.shopping.communitymanagement.entity.OperateLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OperateLogMapper {

    @Insert("INSERT INTO operate_log(admin_id, operate_type, operate_desc, ip) " +
            "VALUES(#{adminId}, #{operateType}, #{operateDesc}, #{ip})")
    @Options(useGeneratedKeys = true, keyProperty = "logId")
    int insert(OperateLog log);

    @Select("SELECT * FROM operate_log ORDER BY operate_time DESC")
    List<OperateLog> findAll();
}
```

---

## 3. XML 映射文件

在 `src/main/resources/mapper/` 目录下创建 `ResidentMapper.xml`：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">

<mapper namespace="com.shopping.communitymanagement.mapper.ResidentMapper">

    <!-- 分页查询 - 联表查楼栋名称 -->
    <select id="selectPage" resultType="Resident">
        SELECT r.*, b.building_name
        FROM resident r
        LEFT JOIN building b ON r.building_id = b.building_id
        <where>
            <if test="name != null and name != ''">
                AND r.name LIKE CONCAT('%', #{name}, '%')
            </if>
            <if test="buildingId != null">
                AND r.building_id = #{buildingId}
            </if>
        </where>
        ORDER BY r.resident_id DESC
        LIMIT #{offset}, #{size}
    </select>

    <!-- 分页计数 -->
    <select id="countPage" resultType="int">
        SELECT COUNT(*)
        FROM resident r
        <where>
            <if test="name != null and name != ''">
                AND r.name LIKE CONCAT('%', #{name}, '%')
            </if>
            <if test="buildingId != null">
                AND r.building_id = #{buildingId}
            </if>
        </where>
    </select>

</mapper>
```

---

## 4. 验收标准

- [ ] 6 个实体类创建完毕，字段与数据库表一致
- [ ] 6 个 Mapper 接口创建完毕，包含所需方法
- [ ] `ResidentMapper.xml` 放置在正确位置，XML 语法正确
- [ ] `mvn clean compile` 编译通过
- [ ] 项目启动无报错
