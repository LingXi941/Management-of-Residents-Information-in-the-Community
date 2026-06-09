# 任务 07：前后端 AJAX 交互联调

## 目标

在前端页面中嵌入 AJAX 代码，完成前后端数据交互。**严格使用三种 AJAX 方式：XMLHttpRequest、jQuery.ajax、fetch。**

## 前置条件

- 任务 05 完成（后端 API 已就绪）
- 任务 06 完成（前端页面 DOM 结构已就绪）

---

## 1. 引入 jQuery

在所有需要使用 `jQuery.ajax` 的 HTML 页面的 `<head>` 中加入：

```html
<script src="https://cdn.bootcdn.net/ajax/libs/jquery/3.7.1/jquery.min.js"></script>
```

然后将 `common.js` 和页面自己的 JS 放在 `</body>` 之前。

---

## 2. 三种 AJAX 方式详细分配

| 序号 | 页面/功能 | AJAX 方式 | API 路径 |
|---|---|---|---|
| 1 | 首页公告加载 | **XMLHttpRequest** | GET /api/building/list |
| 2 | 首页文件列表 | fetch（公用） | — |
| 3 | 用户注册 | **jQuery.ajax** | POST /api/user/register |
| 4 | 用户登录 | **jQuery.ajax** | POST /api/user/login |
| 5 | 住户个人信息查看 | **XMLHttpRequest** | GET /api/resident/myInfo |
| 6 | 住户个人信息修改 | **jQuery.ajax** | POST /api/resident/updateMyInfo |
| 7 | 住户列表分页 | **fetch** | GET /api/resident/page |
| 8 | 新增住户 | **jQuery.ajax** | POST /api/resident/add |
| 9 | 编辑住户 | **jQuery.ajax** | POST /api/resident/update |
| 10 | 删除住户 | **jQuery.ajax** | POST /api/resident/delete |
| 11 | 楼栋列表 | **XMLHttpRequest** | GET /api/building/list |
| 12 | 新增/编辑/删除楼栋 | **jQuery.ajax** | POST |
| 13 | 文件列表 | **fetch** | GET /api/file/list |
| 14 | 文件上传 | **jQuery.ajax** | POST /api/file/upload |
| 15 | 文件下载 | **fetch** | GET /api/file/download |
| 16 | 用户账号列表 | **fetch** | GET /api/user/list |
| 17 | 启用/禁用账号 | **jQuery.ajax** | POST /api/user/toggleStatus |
| 18 | 操作日志列表 | **fetch** | GET /api/log/list |
| 19 | 退出登录 | **jQuery.ajax** | POST /api/user/logout |

---

## 3. 各功能 AJAX 核心代码

### 3.1 XMLHttpRequest 示例 —— 首页公告加载（index.html）

```javascript
// 使用 XMLHttpRequest 加载公告/楼栋信息
function loadBuildingInfo() {
    var xhr = new XMLHttpRequest();
    xhr.open('GET', '/api/building/list', true);
    xhr.onreadystatechange = function() {
        if (xhr.readyState === 4) {
            if (xhr.status === 200) {
                var res = JSON.parse(xhr.responseText);
                if (res.code === 200) {
                    renderBuildingList(res.data);
                } else {
                    showToast('加载失败：' + res.msg, 'error');
                }
            } else {
                showToast('网络异常', 'error');
            }
        }
    };
    xhr.onerror = function() {
        showToast('请求失败，请检查网络', 'error');
    };
    xhr.send();
}
```

### 3.2 XMLHttpRequest 示例 —— 住户个人信息查询（myinfo.html）

```javascript
// 使用 XMLHttpRequest 查询个人信息
function loadMyInfo() {
    var xhr = new XMLHttpRequest();
    xhr.open('GET', '/api/resident/myInfo', true);
    xhr.onreadystatechange = function() {
        if (xhr.readyState === 4 && xhr.status === 200) {
            var res = JSON.parse(xhr.responseText);
            if (res.code === 200 && res.data) {
                fillForm(res.data);
            } else {
                showToast(res.msg, 'error');
            }
        }
    };
    xhr.send();
}
```

### 3.3 jQuery.ajax 示例 —— 用户注册（register.html）

```javascript
// 使用 jQuery.ajax 提交注册
$('#registerForm').on('submit', function(e) {
    e.preventDefault();
    var pwd = $('#pwd').val();
    var confirmPwd = $('#confirmPwd').val();
    if (pwd !== confirmPwd) {
        showToast('两次密码不一致', 'error');
        return;
    }
    var data = {
        username: $('#username').val(),
        pwd: pwd,
        realName: $('#realName').val(),
        phone: $('#phone').val()
    };
    $.ajax({
        url: '/api/user/register',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(res) {
            if (res.code === 200) {
                showToast('注册成功，请登录', 'success');
                setTimeout(function() {
                    window.location.href = '/login.html';
                }, 1500);
            } else {
                showToast(res.msg, 'error');
            }
        },
        error: function() {
            showToast('网络异常', 'error');
        }
    });
});
```

### 3.4 jQuery.ajax 示例 —— 用户登录（login.html）

```javascript
// 使用 jQuery.ajax 提交登录
$('#loginForm').on('submit', function(e) {
    e.preventDefault();
    var data = {
        username: $('#username').val(),
        pwd: $('#pwd').val()
    };
    $.ajax({
        url: '/api/user/login',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(res) {
            if (res.code === 200) {
                sessionStorage.setItem('currentUser', JSON.stringify(res.data));
                showToast('登录成功', 'success');
                if (res.data.role === 1) {
                    window.location.href = '/admin/home.html';
                } else {
                    window.location.href = '/resident/home.html';
                }
            } else {
                showToast(res.msg, 'error');
            }
        },
        error: function() {
            showToast('网络异常', 'error');
        }
    });
});
```

### 3.5 fetch 示例 —— 住户列表分页（admin/resident_list.html）

```javascript
// 使用 fetch 加载分页列表
function loadList(page) {
    page = page || 1;
    var name = $('#searchName').val() || '';
    var buildingId = $('#searchBuilding').val() || '';
    var params = new URLSearchParams({
        page: page,
        size: 10,
        name: name,
        buildingId: buildingId
    });
    fetch('/api/resident/page?' + params.toString())
        .then(function(response) {
            if (!response.ok) throw new Error('网络异常');
            return response.json();
        })
        .then(function(res) {
            if (res.code === 200) {
                renderTable(res.data.list);
                renderPagination(res.data.total, page);
            } else {
                showToast(res.msg, 'error');
            }
        })
        .catch(function(err) {
            showToast('请求失败：' + err.message, 'error');
        });
}
```

### 3.6 fetch 示例 —— 文件下载

```javascript
// 使用 fetch 下载文件
function downloadFile(fileId, fileName) {
    fetch('/api/file/download?fileId=' + fileId)
        .then(function(response) {
            if (!response.ok) throw new Error('下载失败');
            return response.blob();
        })
        .then(function(blob) {
            var url = window.URL.createObjectURL(blob);
            var a = document.createElement('a');
            a.href = url;
            a.download = fileName;
            document.body.appendChild(a);
            a.click();
            a.remove();
            window.URL.revokeObjectURL(url);
            showToast('下载成功', 'success');
        })
        .catch(function(err) {
            showToast('下载失败：' + err.message, 'error');
        });
}
```

### 3.7 jQuery.ajax 示例 —— 新增住户（admin/resident_add.html）

```javascript
// 使用 jQuery.ajax 提交住户信息
$('#residentForm').on('submit', function(e) {
    e.preventDefault();
    var data = {
        name: $('#name').val(),
        gender: $('#gender').val(),
        idCard: $('#idCard').val(),
        phone: $('#phone').val(),
        emergency: $('#emergency').val(),
        buildingId: parseInt($('#buildingId').val()),
        unit: $('#unit').val(),
        room: $('#room').val(),
        checkTime: $('#checkTime').val(),
        remark: $('#remark').val()
    };
    $.ajax({
        url: '/api/resident/add',
        type: 'POST',
        contentType: 'application/json',
        data: JSON.stringify(data),
        success: function(res) {
            if (res.code === 200) {
                showToast('新增成功', 'success');
                setTimeout(function() {
                    window.location.href = '/admin/resident_list.html';
                }, 1000);
            } else {
                showToast(res.msg, 'error');
            }
        },
        error: function() {
            showToast('网络异常', 'error');
        }
    });
});
```

### 3.8 jQuery.ajax 示例 —— 删除住户

```javascript
// 使用 jQuery.ajax 删除住户
function deleteResident(id) {
    confirmDialog('确认删除该住户信息？', function() {
        $.ajax({
            url: '/api/resident/delete',
            type: 'POST',
            data: { residentId: id },
            success: function(res) {
                if (res.code === 200) {
                    showToast('删除成功', 'success');
                    loadList(currentPage);
                } else {
                    showToast(res.msg, 'error');
                }
            },
            error: function() {
                showToast('网络异常', 'error');
            }
        });
    });
}
```

### 3.9 fetch 示例 —— 文件列表加载

```javascript
// 使用 fetch 加载文件列表
function loadFileList() {
    fetch('/api/file/list')
        .then(function(res) { return res.json(); })
        .then(function(res) {
            if (res.code === 200) {
                renderFileTable(res.data);
            } else {
                showToast(res.msg, 'error');
            }
        })
        .catch(function(err) {
            showToast('加载失败：' + err.message, 'error');
        });
}
```

### 3.10 jQuery.ajax 示例 —— 文件上传

```javascript
// 使用 jQuery.ajax 上传文件
$('#uploadForm').on('submit', function(e) {
    e.preventDefault();
    var formData = new FormData();
    var fileInput = $('#fileInput')[0];
    if (!fileInput.files[0]) {
        showToast('请选择文件', 'error');
        return;
    }
    formData.append('file', fileInput.files[0]);
    $.ajax({
        url: '/api/file/upload',
        type: 'POST',
        data: formData,
        processData: false,
        contentType: false,
        success: function(res) {
            if (res.code === 200) {
                showToast('上传成功', 'success');
                loadFileList();
            } else {
                showToast(res.msg, 'error');
            }
        },
        error: function() {
            showToast('网络异常', 'error');
        }
    });
});
```

---

## 4. 全局登录状态处理

在每个需要登录的页面 `onload` 时调用：

```javascript
$(function() {
    // 加载当前用户信息
    $.ajax({
        url: '/api/user/current',
        type: 'GET',
        success: function(res) {
            if (res.code === 200) {
                sessionStorage.setItem('currentUser', JSON.stringify(res.data));
                updateNavbar(res.data);
            } else {
                window.location.href = '/login.html';
            }
        },
        error: function() {
            window.location.href = '/login.html';
        }
    });
});
```

---

## 5. 验收标准

- [ ] 所有 19 个 AJAX 交互全部实现
- [ ] **XMLHttpRequest** 至少用于 3 个不同功能（公告、个人信息、楼栋列表）
- [ ] **jQuery.ajax** 至少用于 8 个不同功能（注册、登录、CRUD 操作）
- [ ] **fetch** 至少用于 4 个不同功能（分页列表、文件下载、文件列表、日志列表）
- [ ] 前端表单校验 + 后端参数校验双重保障
- [ ] 操作成功/失败均有弹窗提示
- [ ] 未登录用户无法访问需登录的页面
- [ ] 普通用户无法访问管理员页面
- [ ] 文件上传/下载功能正常
- [ ] 分页功能正确
