// 获取当前登录用户
function getCurrentUser() {
    var userStr = sessionStorage.getItem('currentUser');
    return userStr ? JSON.parse(userStr) : null;
}

// 检查登录状态
function requireLogin() {
    var user = getCurrentUser();
    if (!user) {
        window.location.href = '/login.html';
        return null;
    }
    return user;
}

// 检查管理员权限
function requireAdmin() {
    var user = requireLogin();
    if (user && user.role !== 1) {
        alert('无管理员权限');
        window.location.href = '/login.html';
        return null;
    }
    return user;
}

// 提示弹窗
function showToast(msg, type) {
    var bgColor = type === 'success' ? '#27ae60' : type === 'error' ? '#e74c3c' : '#3498db';
    var div = document.createElement('div');
    div.style.cssText = 'position:fixed;top:20px;left:50%;transform:translateX(-50%);padding:12px 30px;' +
        'background:' + bgColor + ';color:#fff;border-radius:6px;z-index:9999;font-size:15px;' +
        'box-shadow:0 2px 10px rgba(0,0,0,0.2);transition:opacity 0.3s;';
    div.textContent = msg;
    document.body.appendChild(div);
    setTimeout(function() { div.style.opacity = '0'; setTimeout(function() { div.remove(); }, 300); }, 2000);
}

// 确认弹窗
function confirmDialog(msg, callback) {
    if (confirm(msg)) { callback(); }
}

// 退出登录
function logout() {
    $.ajax({
        url: '/api/user/logout', type: 'POST',
        success: function() {
            sessionStorage.removeItem('currentUser');
            window.location.href = '/login.html';
        }
    });
}

// 更新导航栏
function updateNavbar(user) {
    var navLinks = document.getElementById('navLinks');
    if (!navLinks) return;
    if (!user) {
        navLinks.innerHTML = '<li><a href="/index.html">首页</a></li>' +
            '<li><a href="/register.html">注册</a></li>' +
            '<li><a href="/login.html">登录</a></li>';
    } else if (user.role === 1) {
        navLinks.innerHTML = '<li><a href="/admin/home.html">首页</a></li>' +
            '<li><a href="/admin/resident_list.html">住户管理</a></li>' +
            '<li><a href="/admin/building_list.html">楼栋管理</a></li>' +
            '<li><a href="/admin/file_list.html">公告管理</a></li>' +
            '<li><a href="/admin/user_list.html">账号管理</a></li>' +
            '<li><a href="/admin/log_list.html">操作日志</a></li>' +
            '<li><a href="javascript:logout()">退出</a></li>';
        document.getElementById('userInfo').textContent = user.realName || user.username;
    } else {
        navLinks.innerHTML = '<li><a href="/index.html">首页</a></li>' +
            '<li><a href="/resident/home.html">个人中心</a></li>' +
            '<li><a href="/resident/myinfo.html">我的信息</a></li>' +
            '<li><a href="javascript:logout()">退出</a></li>';
        document.getElementById('userInfo').textContent = user.realName || user.username;
    }
}

// 页面初始化：加载当前用户
function initPage(adminOnly) {
    $.ajax({
        url: '/api/user/current', type: 'GET',
        success: function(res) {
            if (res.code === 200) {
                sessionStorage.setItem('currentUser', JSON.stringify(res.data));
                if (adminOnly && res.data.role !== 1) {
                    window.location.href = '/login.html';
                    return;
                }
                updateNavbar(res.data);
            } else {
                if (adminOnly || window.location.pathname.indexOf('/admin/') >= 0 ||
                    window.location.pathname.indexOf('/resident/') >= 0) {
                    window.location.href = '/login.html';
                } else {
                    updateNavbar(null);
                }
            }
        },
        error: function() {
            updateNavbar(null);
        }
    });
}
