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

// 确认弹窗（自定义模态框）
function confirmDialog(msg, callback) {
    // 移除已存在的确认弹窗
    var existing = document.getElementById('customConfirmOverlay');
    if (existing) existing.remove();

    var overlay = document.createElement('div');
    overlay.id = 'customConfirmOverlay';
    overlay.style.cssText = 'position:fixed;top:0;left:0;width:100%;height:100%;' +
        'background:rgba(0,0,0,0.45);z-index:10000;display:flex;justify-content:center;align-items:center;';

    var box = document.createElement('div');
    box.style.cssText = 'background:#fff;border-radius:8px;padding:28px 32px;max-width:400px;width:90%;' +
        'box-shadow:0 4px 20px rgba(0,0,0,0.25);text-align:center;';

    var icon = document.createElement('div');
    icon.style.cssText = 'font-size:36px;margin-bottom:12px;';
    icon.textContent = '⚠️';

    var p = document.createElement('p');
    p.style.cssText = 'font-size:16px;color:#333;margin:0 0 24px;line-height:1.6;';
    p.textContent = msg;

    var btnRow = document.createElement('div');
    btnRow.style.cssText = 'display:flex;gap:12px;justify-content:center;';

    var cancelBtn = document.createElement('button');
    cancelBtn.textContent = '取消';
    cancelBtn.style.cssText = 'padding:8px 24px;border:1px solid #ccc;border-radius:4px;' +
        'background:#f5f5f5;color:#666;cursor:pointer;font-size:14px;';
    cancelBtn.onclick = function() { overlay.remove(); };

    var okBtn = document.createElement('button');
    okBtn.textContent = '确定';
    okBtn.style.cssText = 'padding:8px 24px;border:none;border-radius:4px;' +
        'background:#e74c3c;color:#fff;cursor:pointer;font-size:14px;';
    okBtn.onclick = function() {
        overlay.remove();
        callback();
    };

    btnRow.appendChild(cancelBtn);
    btnRow.appendChild(okBtn);
    box.appendChild(icon);
    box.appendChild(p);
    box.appendChild(btnRow);
    overlay.appendChild(box);

    // 点击遮罩关闭
    overlay.onclick = function(e) {
        if (e.target === overlay) overlay.remove();
    };

    document.body.appendChild(overlay);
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

// 导航栏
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
            '<li class="nav-dropdown">' +
            '<a href="javascript:void(0)" id="billToggle">账单</a>' +
            '<ul class="dropdown-menu" id="billDropdown">' +
            '<li><a href="/admin/bill_manage.html">账单管理</a></li>' +
            '<li><a href="/admin/bill_send.html">发送账单</a></li>' +
            '</ul></li>' +
            '<li><a href="/admin/file_list.html">公告管理</a></li>' +
            '<li><a href="/admin/user_list.html">账号管理</a></li>' +
            '<li><a href="/admin/log_list.html">操作日志</a></li>' +
            '<li><a href="javascript:logout()">退出</a></li>';
        // 点击切换下拉菜单
        setTimeout(function() {
            var toggle = document.getElementById('billToggle');
            var dropdown = document.getElementById('billDropdown');
            if (toggle && dropdown) {
                toggle.onclick = function(e) {
                    e.stopPropagation();
                    dropdown.classList.toggle('show');
                };
            }
        }, 0);
        document.getElementById('userInfo').textContent = user.realName || user.username;
    } else {
        navLinks.innerHTML = '<li><a href="/index.html">首页</a></li>' +
            '<li><a href="/resident/home.html">个人中心</a></li>' +
            '<li><a href="/resident/bill.html">我的账单</a></li>' +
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

// 点击页面其他区域关闭账单下拉菜单
document.addEventListener('click', function(e) {
    var dropdown = document.getElementById('billDropdown');
    var toggle = document.getElementById('billToggle');
    if (dropdown && dropdown.classList.contains('show')) {
        if (!toggle || !toggle.contains(e.target)) {
            dropdown.classList.remove('show');
        }
    }
});
