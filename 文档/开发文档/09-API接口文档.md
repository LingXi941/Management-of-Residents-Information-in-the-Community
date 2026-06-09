# API 接口文档

> **项目**：小区住户管理系统  
> **版本**：v1.0  
> **Base URL**：`http://localhost:8080`  
> **数据格式**：请求/响应均为 JSON，上传文件使用 `multipart/form-data`

---

## 1. 通用说明

### 1.1 统一响应格式

```json
{
    "code": 200,        // 状态码：200-成功，401-未登录，403-无权限，500-失败
    "msg": "操作成功",   // 提示信息
    "data": {}           // 响应数据，失败时为 null
}
```

### 1.2 认证方式

使用 **Session** 认证。登录成功后后端自动维护 Session，前端无需手动传 Token。跨域请求需携带 Cookie。

### 1.3 角色说明

| 角色 | role 值 | 说明 |
|---|---|---|
| 系统管理员 | 1 | 全量操作权限 |
| 普通住户 | 2 | 仅可操作个人信息和公开资源 |

---

## 2. 用户模块 `/api/user`

### 2.1 用户注册

> 公开接口，无需登录

| 项目 | 内容 |
|---|---|
| URL | `/api/user/register` |
| 方法 | POST |
| Content-Type | application/json |
| 前端 AJAX | **jQuery.ajax** |

**请求体：**

```json
{
    "username": "zhangsan",    // String, 必填, 登录账号
    "pwd": "123456",           // String, 必填, 明文密码（后端 MD5 加密存储）
    "realName": "张三",        // String, 选填, 真实姓名
    "phone": "13800138000",    // String, 选填, 手机号
    "role": 2,                 // Integer, 选填, 账户类型：1-管理员 2-住户（默认2）
    "buildingId": 1,           // Integer, 选填, 所属楼栋ID（role=2时有效）
    "unit": "1单元",           // String, 选填, 单元号（role=2时有效）
    "room": "101",             // String, 选填, 房间号（role=2时有效）
    "residentType": 1          // Integer, 选填, 住户类型：1-户主 2-成员（默认2，role=2时有效）
}
```

> **管理员注册**：当 `role=1` 时，用户创建后 `approval_status=0`（待审批），无法立即登录。
> 需等待现有管理员在「账号管理 → 管理员注册审批」中通过后，才能登录。
> **住户注册**：当 `role=2`（或不传）时，自动创建住户记录，`approval_status=1`（自动通过）。

**成功响应：**

```json
{ "code": 200, "msg": "注册成功", "data": null }
```

**错误响应：**

```json
{ "code": 500, "msg": "用户名已存在", "data": null }
```

> **自动关联功能**：注册成功后，系统会自动创建一条住户记录（`resident` 表）。
> 姓名字段取自注册时的 `realName`（若未填则用 `username`），手机号取自 `phone`；
> 身份证默认「待完善」，楼栋/单元/房号优先使用注册时填写的值（未填则为默认值）；
> 住户类型取自 `residentType`（默认2-成员）。若选择「户主」且该房间已存在户主，注册会失败。
> 用户可在登录后通过「个人中心」页面补充完善信息，或由管理员编辑。

---

### 2.2 用户登录

> 公开接口，无需登录

| 项目 | 内容 |
|---|---|
| URL | `/api/user/login` |
| 方法 | POST |
| Content-Type | application/json |
| 前端 AJAX | **jQuery.ajax** |

**请求体：**

```json
{
    "username": "zhangsan",    // String, 必填
    "pwd": "123456"            // String, 必填
}
```

**成功响应：**

```json
{
    "code": 200,
    "msg": "登录成功",
    "data": {
        "userId": 2,
        "username": "zhangsan",
        "realName": "张三",
        "phone": "13800138000",
        "role": 2,             // 1-管理员  2-普通住户
        "status": 1,
        "createTime": "2026-06-01T12:00:00"
    }
}
```

> 注意：响应中 `pwd` 为 null，不返回密码。前端需根据 `role` 跳转不同页面。

**错误响应：**

```json
{ "code": 500, "msg": "账号不存在" }
{ "code": 500, "msg": "密码错误" }
{ "code": 500, "msg": "账号已被禁用，请联系管理员" }
{ "code": 500, "msg": "管理员账号正在等待审批，请耐心等待" }
{ "code": 500, "msg": "管理员注册申请已被拒绝" }
```

---

### 2.3 退出登录

> 需登录

| 项目 | 内容 |
|---|---|
| URL | `/api/user/logout` |
| 方法 | POST |

**成功响应：**

```json
{ "code": 200, "msg": "已退出", "data": null }
```

---

### 2.4 获取当前登录用户

> 需登录。用于页面初始化时验证登录状态和获取角色信息。

| 项目 | 内容 |
|---|---|
| URL | `/api/user/current` |
| 方法 | GET |

**成功响应：**

```json
{ "code": 200, "msg": "操作成功", "data": { "userId": 2, "username": "zhangsan", "role": 2, ... } }
```

**未登录：**

```json
{ "code": 401, "msg": "未登录", "data": null }
```

---

### 2.5 查询所有住户账号

> 需管理员权限

| 项目 | 内容 |
|---|---|
| URL | `/api/user/list` |
| 方法 | GET |
| 前端 AJAX | **fetch** |

**成功响应：**

```json
{
    "code": 200,
    "data": [
        {
            "userId": 2,
            "username": "zhangsan",
            "realName": "张三",
            "phone": "13800138000",
            "status": 1,       // 0-禁用  1-正常
            "residentType": 1,  // 1-户主  2-成员
            "residentId": 1,    // 关联的住户ID
            "createTime": "2026-06-01T12:00:00"
        }
    ]
}
```

**无权限：**

```json
{ "code": 500, "msg": "无管理员权限" }
```

---

### 2.6 启用/禁用账号

> 需管理员权限

| 项目 | 内容 |
|---|---|
| URL | `/api/user/toggleStatus` |
| 方法 | POST |
| Content-Type | application/x-www-form-urlencoded |
| 前端 AJAX | **jQuery.ajax** |

**请求参数（Form Data）：**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| userId | Integer | 是 | 用户 ID |
| status | Integer | 是 | 0-禁用  1-启用 |

**成功响应：**

```json
{ "code": 200, "msg": "操作成功", "data": null }
```

---

### 2.7 修改住户类型（户主/成员）

> 需管理员权限。将住户设为户主时会校验该房间是否已存在户主。

| 项目 | 内容 |
|---|---|
| URL | `/api/user/changeResidentType` |
| 方法 | POST |
| Content-Type | application/x-www-form-urlencoded |
| 前端 AJAX | **jQuery.ajax** |

**请求参数（Form Data）：**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| residentId | Integer | 是 | 住户 ID |
| residentType | Integer | 是 | 1-户主  2-成员 |

**成功响应：**

```json
{ "code": 200, "msg": "已设为户主", "data": null }
```

**错误响应（房间已有户主）：**

```json
{ "code": 500, "msg": "该房间（1单元101室）已存在户主「张三」，一个房间只能有一个户主" }
```

> **同步机制**：修改后会在「住户管理」页面同步更新该账号的住户身份展示。

---

### 2.8 查询待审批管理员

> 需管理员权限。返回所有管理员账号（role=1），按审批状态排序（待审批优先），含审批人信息。

| 项目 | 内容 |
|---|---|
| URL | `/api/user/pendingAdmins` |
| 方法 | GET |
| 前端 AJAX | **fetch** |

**成功响应：**

```json
{
    "code": 200,
    "data": [
        {
            "userId": 5,
            "username": "admin2",
            "realName": "李四",
            "phone": "13900139000",
            "role": 1,
            "status": 1,
            "approvalStatus": 0,
            "approvedBy": null,
            "approvedByName": null,
            "approveTime": null,
            "createTime": "2026-06-09T14:30:00"
        },
        {
            "userId": 1,
            "username": "admin",
            "realName": "系统管理员",
            "approvalStatus": 1,
            "approvedBy": null,
            "approvedByName": null,
            "approveTime": null,
            "createTime": "2026-06-01T10:00:00"
        }
    ]
}
```

> - `approvalStatus`：0-待审批（黄色高亮） 1-已通过（绿色） 2-已拒绝（红色半透明）
> - `approvedByName`：审批人姓名，仅审批后显示；`approveTime`：审批时间
> - 待审批记录显示 [通过] [拒绝] 按钮；已处理记录显示「已完成」

---

### 2.9 审批管理员注册

> 需管理员权限。通过或拒绝管理员的注册申请，自动记录审批人和审批时间。

| 项目 | 内容 |
|---|---|
| URL | `/api/user/approveAdmin` |
| 方法 | POST |
| Content-Type | application/x-www-form-urlencoded |
| 前端 AJAX | **jQuery.ajax** |

**请求参数（Form Data）：**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| userId | Integer | 是 | 待审批的用户 ID |
| approvalStatus | Integer | 是 | 1-通过  2-拒绝 |

**成功响应：**

```json
{ "code": 200, "msg": "已通过", "data": null }
```

> 审批通过后：`approval_status=1`、记录审批人 `approved_by` 和 `approve_time`，用户即可登录。
> 审批拒绝后：`approval_status=2`，同时记录审批人和时间，用户登录时提示「管理员注册申请已被拒绝」。

---

## 3. 住户信息模块 `/api/resident`

### 3.1 分页查询住户列表

> 公开接口

| 项目 | 内容 |
|---|---|
| URL | `/api/resident/page` |
| 方法 | GET |
| 前端 AJAX | **fetch** |

**请求参数（Query String）：**

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|---|---|---|---|---|
| page | int | 否 | 1 | 页码 |
| size | int | 否 | 10 | 每页条数 |
| name | String | 否 | — | 姓名模糊搜索 |
| buildingId | Integer | 否 | — | 楼栋筛选 |

**请求示例：**

```
/api/resident/page?page=1&size=10&name=张三&buildingId=1
```

**成功响应：**

```json
{
    "code": 200,
    "data": {
        "total": 25,
        "list": [
            {
                "residentId": 1,
                "name": "张三",
                "gender": "男",
                "idCard": "440****1234",          // 已脱敏
                "phone": "138****8000",           // 已脱敏
                "emergency": "李四",
                "buildingId": 1,
                "buildingName": "1栋",            // 联表查询
                "unit": "1单元",
                "room": "101",
                "checkTime": "2026-01-15",
                "residentType": 1,               // 1-户主  2-成员
                "remark": null
            }
        ]
    }
}
```

> 注意：列表查询返回的身份证书和手机号已做脱敏处理。

---

### 3.2 查询住户详情

> 公开接口（管理员编辑时使用）

| 项目 | 内容 |
|---|---|
| URL | `/api/resident/detail` |
| 方法 | GET |

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| residentId | Integer | 是 | 住户 ID |

**成功响应：**

```json
{
    "code": 200,
    "data": {
        "residentId": 1,
        "userId": 2,
        "name": "张三",
        "gender": "男",
        "idCard": "440123199001011234",          // 完整信息
        "phone": "13800138000",
        "emergency": "李四",
        "buildingId": 1,
        "unit": "1单元",
        "room": "101",
        "checkTime": "2026-01-15",
        "residentType": 1,                       // 1-户主  2-成员
        "remark": null
    }
}
```

---

### 3.3 查询当前用户的住户信息

> 需登录（普通住户查看自己档案）

| 项目 | 内容 |
|---|---|
| URL | `/api/resident/myInfo` |
| 方法 | GET |
| 前端 AJAX | **XMLHttpRequest** |

**成功响应：** 同 `/api/resident/detail`。

**未登记时：** `data` 为 `null`，前端显示"暂无住户信息"。

---

### 3.4 新增住户

> 需管理员权限

| 项目 | 内容 |
|---|---|
| URL | `/api/resident/add` |
| 方法 | POST |
| Content-Type | application/json |
| 前端 AJAX | **jQuery.ajax** |

**请求体：**

```json
{
    "name": "张三",            // String, 必填
    "gender": "男",           // String, 选填
    "idCard": "440123199001011234",  // String, 必填
    "phone": "13800138000",   // String, 必填
    "emergency": "李四",       // String, 选填
    "buildingId": 1,          // Integer, 必填
    "unit": "1单元",          // String, 必填
    "room": "101",            // String, 必填
    "residentType": 1,        // Integer, 必填, 1-户主 2-成员
    "checkTime": "2026-01-15",// String, 选填, 日期格式 yyyy-MM-dd
    "remark": ""              // String, 选填
}
```

**成功响应：**

```json
{ "code": 200, "msg": "新增成功", "data": null }
```

---

### 3.5 编辑住户（管理员）

> 需管理员权限

| 项目 | 内容 |
|---|---|
| URL | `/api/resident/update` |
| 方法 | POST |
| Content-Type | application/json |
| 前端 AJAX | **jQuery.ajax** |

**请求体：** 同新增，但必须包含 `residentId`。

```json
{
    "residentId": 1,         // Integer, 必填
    "name": "张三",
    "gender": "男",
    "idCard": "440123199001011234",
    "phone": "13900139000",
    "emergency": "李四",
    "buildingId": 1,
    "unit": "2单元",
    "room": "202",
    "residentType": 1,
    "checkTime": "2026-03-01",
    "remark": "已搬家"
}
```

**成功响应：**

```json
{ "code": 200, "msg": "修改成功", "data": null }
```

---

### 3.6 编辑个人信息（普通住户）

> 需登录（普通住户），仅允许修改手机号和紧急联系人

| 项目 | 内容 |
|---|---|
| URL | `/api/resident/updateMyInfo` |
| 方法 | POST |
| Content-Type | application/json |
| 前端 AJAX | **jQuery.ajax** |

**请求体：**

```json
{
    "phone": "13900139000",
    "emergency": "王五"
}
```

> 注意：后端会忽略其他字段，仅更新 `phone` 和 `emergency`。

**成功响应：**

```json
{ "code": 200, "msg": "修改成功", "data": null }
```

---

### 3.7 删除住户

> 需管理员权限

| 项目 | 内容 |
|---|---|
| URL | `/api/resident/delete` |
| 方法 | POST |
| Content-Type | application/x-www-form-urlencoded |
| 前端 AJAX | **jQuery.ajax** |

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| residentId | Integer | 是 | 住户 ID |

**成功响应：**

```json
{ "code": 200, "msg": "删除成功", "data": null }
```

---

## 4. 楼栋模块 `/api/building`

### 4.1 查询所有楼栋

> 公开接口

| 项目 | 内容 |
|---|---|
| URL | `/api/building/list` |
| 方法 | GET |
| 前端 AJAX | **XMLHttpRequest** |

**成功响应：**

```json
{
    "code": 200,
    "data": [
        { "buildingId": 1, "buildingName": "1栋", "address": "小区东侧", "status": 1 },
        { "buildingId": 2, "buildingName": "2栋", "address": "小区西侧", "status": 1 }
    ]
}
```

---

### 4.2 新增楼栋

> 需管理员权限

| 项目 | 内容 |
|---|---|
| URL | `/api/building/add` |
| 方法 | POST |
| Content-Type | application/json |
| 前端 AJAX | **jQuery.ajax** |

**请求体：**

```json
{
    "buildingName": "4栋",
    "address": "小区北侧"
}
```

**成功响应：**

```json
{ "code": 200, "msg": "新增成功", "data": null }
```

---

### 4.3 编辑楼栋

> 需管理员权限

| 项目 | 内容 |
|---|---|
| URL | `/api/building/update` |
| 方法 | POST |
| Content-Type | application/json |
| 前端 AJAX | **jQuery.ajax** |

**请求体：**

```json
{
    "buildingId": 1,
    "buildingName": "1栋",
    "address": "小区东侧（靠近大门）"
}
```

**成功响应：**

```json
{ "code": 200, "msg": "修改成功", "data": null }
```

---

### 4.4 删除楼栋

> 需管理员权限

| 项目 | 内容 |
|---|---|
| URL | `/api/building/delete` |
| 方法 | POST |
| Content-Type | application/x-www-form-urlencoded |
| 前端 AJAX | **jQuery.ajax** |

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| buildingId | Integer | 是 | 楼栋 ID |

**成功响应：**

```json
{ "code": 200, "msg": "删除成功", "data": null }
```

---

## 5. 公告/文件模块 `/api/file`

> 公告支持两种形式：纯文字公告（标题+正文）和带附件的公告（标题+正文+文件）。

### 5.1 查询公告/文件列表

> 公开接口，仅返回 status=1 的记录

| 项目 | 内容 |
|---|---|
| URL | `/api/file/list` |
| 方法 | GET |
| 前端 AJAX | **fetch** |

**成功响应：**

```json
{
    "code": 200,
    "data": [
        {
            "fileId": 1,
            "fileName": "端午节祝福",
            "content": "亲爱的各位住户：\\n\\n端午佳节将至...",
            "filePath": null,
            "uploadUser": 1,
            "uploadTime": "2026-06-09T10:00:00",
            "status": 1
        }
    ]
}
```

> `content` 为公告正文（纯文字公告有值），`filePath` 为附件存储路径（纯文字公告为 null）。

---

### 5.2 发布公告/上传文件

> 需管理员权限。支持发布纯文字公告或带附件的公告。

| 项目 | 内容 |
|---|---|
| URL | `/api/file/upload` |
| 方法 | POST |
| Content-Type | multipart/form-data |
| 前端 AJAX | **jQuery.ajax**（processData: false, contentType: false） |

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| fileName | String | 是（纯文字公告） | 公告标题 |
| content | String | 否 | 公告正文内容 |
| file | File | 否 | 附件（可选，纯文字公告不传） |

**jQuery 示例（纯文字公告）：**

```javascript
var formData = new FormData();
formData.append('fileName', '端午节祝福');
formData.append('content', '亲爱的各位住户...');
$.ajax({ url: '/api/file/upload', type: 'POST', data: formData, processData: false, contentType: false });
```

**成功响应：**

```json
{ "code": 200, "msg": "发布成功", "data": null }
```

---

### 5.3 编辑公告

> 需管理员权限。仅可编辑标题和正文，附件不可更换。

| 项目 | 内容 |
|---|---|
| URL | `/api/file/update` |
| 方法 | POST |
| Content-Type | application/json |
| 前端 AJAX | **jQuery.ajax** |

**请求体：**

```json
{
    "fileId": 1,
    "fileName": "端午节祝福（修订）",
    "content": "修改后的正文内容..."
}
```

**成功响应：**

```json
{ "code": 200, "msg": "编辑成功", "data": null }
```

---

### 5.4 下载文件

> 公开接口

| 项目 | 内容 |
|---|---|
| URL | `/api/file/download` |
| 方法 | GET |
| 响应类型 | application/octet-stream（浏览器触发下载） |
| 前端 AJAX | **fetch**（blob 方式） |

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| fileId | Integer | 是 | 文件 ID |

**前端示例：**

```javascript
fetch('/api/file/download?fileId=' + fileId)
    .then(res => res.blob())
    .then(blob => {
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileName;
        a.click();
        URL.revokeObjectURL(url);
    });
```

---

### 5.5 删除公告/文件

> 需管理员权限（软删除，status 设为 0）

| 项目 | 内容 |
|---|---|
| URL | `/api/file/delete` |
| 方法 | POST |
| Content-Type | application/x-www-form-urlencoded |
| 前端 AJAX | **jQuery.ajax** |

**请求参数：**

| 参数 | 类型 | 必填 | 说明 |
|---|---|---|---|
| fileId | Integer | 是 | 公告/文件 ID |

**成功响应：**

```json
{ "code": 200, "msg": "删除成功", "data": null }
```

---

## 6. 操作日志模块 `/api/log`

### 6.1 查询操作日志

> 需管理员权限

| 项目 | 内容 |
|---|---|
| URL | `/api/log/list` |
| 方法 | GET |
| 前端 AJAX | **fetch** |

**成功响应：**

```json
{
    "code": 200,
    "data": [
        {
            "logId": 1,
            "adminId": 1,
            "operateType": "新增住户",
            "operateDesc": "新增住户：张三",
            "operateTime": "2026-06-01T12:30:00",
            "ip": "127.0.0.1"
        }
    ]
}
```

---

## 7. 接口汇总表

| 序号 | 接口 | 方法 | 认证 | 角色 | 前端 AJAX |
|---|---|---|---|---|---|
| 1 | /api/user/register | POST | 否 | 公开 | jQuery.ajax |
| 2 | /api/user/login | POST | 否 | 公开 | jQuery.ajax |
| 3 | /api/user/logout | POST | 是 | 通用 | jQuery.ajax |
| 4 | /api/user/current | GET | 是 | 通用 | jQuery.ajax |
| 5 | /api/user/list | GET | 是 | 管理员 | fetch |
| 6 | /api/user/toggleStatus | POST | 是 | 管理员 | jQuery.ajax |
| 7 | /api/user/changeResidentType | POST | 是 | 管理员 | jQuery.ajax |
| 8 | /api/user/pendingAdmins | GET | 是 | 管理员 | fetch |
| 9 | /api/user/approveAdmin | POST | 是 | 管理员 | jQuery.ajax |
| 10 | /api/resident/page | GET | 否 | 公开 | fetch |
| 11 | /api/resident/detail | GET | 否 | 公开 | jQuery.ajax |
| 12 | /api/resident/myInfo | GET | 是 | 住户 | XMLHttpRequest |
| 13 | /api/resident/add | POST | 是 | 管理员 | jQuery.ajax |
| 14 | /api/resident/update | POST | 是 | 管理员 | jQuery.ajax |
| 15 | /api/resident/updateMyInfo | POST | 是 | 住户 | jQuery.ajax |
| 16 | /api/resident/delete | POST | 是 | 管理员 | jQuery.ajax |
| 17 | /api/building/list | GET | 否 | 公开 | XMLHttpRequest |
| 18 | /api/building/add | POST | 是 | 管理员 | jQuery.ajax |
| 19 | /api/building/update | POST | 是 | 管理员 | jQuery.ajax |
| 20 | /api/building/delete | POST | 是 | 管理员 | jQuery.ajax |
| 21 | /api/file/list | GET | 否 | 公开 | fetch |
| 22 | /api/file/upload | POST | 是 | 管理员 | jQuery.ajax |
| 23 | /api/file/update | POST | 是 | 管理员 | jQuery.ajax |
| 24 | /api/file/download | GET | 否 | 公开 | fetch |
| 25 | /api/file/delete | POST | 是 | 管理员 | jQuery.ajax |
| 26 | /api/log/list | GET | 是 | 管理员 | fetch |

---

## 8. 错误码说明

| code | 含义 | 触发场景 |
|---|---|---|
| 200 | 成功 | 正常响应 |
| 401 | 未登录 | Session 中无用户信息 |
| 403 | 无权限 | 非管理员访问管理员接口 |
| 500 | 业务异常 | 参数校验失败、用户名重复、密码错误、数据库操作失败等 |

> 系统异常（如空指针、数据库连接失败）由 `GlobalExceptionHandler` 统一拦截，返回 `code: 500, msg: "系统异常，请联系管理员"`。
