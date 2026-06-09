-- ============================================
-- 小区住户管理系统 - 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS community_management
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE community_management;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS user (
    user_id     INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录账号',
    pwd         VARCHAR(100) NOT NULL COMMENT 'MD5加密密码',
    real_name   VARCHAR(50)  NULL COMMENT '真实姓名',
    phone       VARCHAR(20)  NULL COMMENT '手机号',
    role        INT          NOT NULL DEFAULT 2 COMMENT '角色：1-管理员 2-普通住户',
    status      INT          NOT NULL DEFAULT 1 COMMENT '账号状态：0-禁用 1-正常',
    approval_status TINYINT  NOT NULL DEFAULT 1 COMMENT '审批状态：0-待审批 1-已通过 2-已拒绝',
    approved_by   INT          NULL COMMENT '审批人用户ID',
    approve_time  DATETIME     NULL COMMENT '审批时间',
    create_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 管理员表
CREATE TABLE IF NOT EXISTS admin (
    admin_id    INT AUTO_INCREMENT PRIMARY KEY COMMENT '管理员ID',
    user_id     INT         NOT NULL COMMENT '关联用户ID',
    name        VARCHAR(50) NOT NULL COMMENT '管理员姓名',
    phone       VARCHAR(20) NULL COMMENT '手机号',
    create_time DATETIME    NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    CONSTRAINT fk_admin_user FOREIGN KEY (user_id) REFERENCES user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 3. 楼栋表
CREATE TABLE IF NOT EXISTS building (
    building_id   INT AUTO_INCREMENT PRIMARY KEY COMMENT '楼栋ID',
    building_name VARCHAR(50)  NOT NULL COMMENT '楼栋名称',
    address       VARCHAR(200) NULL COMMENT '楼栋位置',
    status        INT          NOT NULL DEFAULT 1 COMMENT '状态：0-停用 1-正常',
    UNIQUE KEY uk_building_name (building_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='楼栋表';

-- 4. 住户信息表
CREATE TABLE IF NOT EXISTS resident (
    resident_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '住户ID',
    user_id     INT          NOT NULL COMMENT '关联用户ID',
    name        VARCHAR(50)  NOT NULL COMMENT '姓名',
    gender      VARCHAR(10)  NULL COMMENT '性别',
    id_card     VARCHAR(30)  NOT NULL COMMENT '身份证号',
    phone       VARCHAR(20)  NOT NULL COMMENT '联系电话',
    emergency   VARCHAR(50)  NULL COMMENT '紧急联系人',
    building_id INT          NOT NULL COMMENT '所属楼栋ID',
    unit        VARCHAR(20)  NOT NULL COMMENT '单元号',
    room        VARCHAR(20)  NOT NULL COMMENT '房间号',
    check_time  DATE         NULL COMMENT '入住时间',
    resident_type TINYINT    NOT NULL DEFAULT 2 COMMENT '住户类型：1-户主 2-成员',
    remark      VARCHAR(200) NULL COMMENT '备注',
    CONSTRAINT fk_resident_user FOREIGN KEY (user_id) REFERENCES user(user_id),
    CONSTRAINT fk_resident_building FOREIGN KEY (building_id) REFERENCES building(building_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='住户信息表';

-- 5. 文件/公告表
CREATE TABLE IF NOT EXISTS file (
    file_id     INT AUTO_INCREMENT PRIMARY KEY COMMENT '文件/公告ID',
    file_name   VARCHAR(100) NOT NULL COMMENT '文件名称/公告标题',
    content     TEXT         NULL COMMENT '公告正文内容',
    file_path   VARCHAR(255) NULL COMMENT '服务器存储路径（纯文字公告可为空）',
    upload_user INT          NOT NULL COMMENT '上传管理员ID',
    upload_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    status      INT          NOT NULL DEFAULT 1 COMMENT '状态：0-下架 1-正常',
    CONSTRAINT fk_file_user FOREIGN KEY (upload_user) REFERENCES user(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件/公告表';

-- 6. 操作日志表
CREATE TABLE IF NOT EXISTS operate_log (
    log_id       INT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    admin_id     INT          NOT NULL COMMENT '操作管理员ID',
    operate_type VARCHAR(50)  NOT NULL COMMENT '操作类型',
    operate_desc VARCHAR(255) NULL COMMENT '操作描述',
    operate_time DATETIME     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    ip           VARCHAR(50)  NULL COMMENT '操作IP',
    CONSTRAINT fk_log_admin FOREIGN KEY (admin_id) REFERENCES admin(admin_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 7. 缴费记录表
CREATE TABLE IF NOT EXISTS payment (
    payment_id    INT AUTO_INCREMENT PRIMARY KEY COMMENT '缴费记录ID',
    resident_id   INT            NOT NULL COMMENT '住户ID',
    pay_year      INT            NOT NULL COMMENT '缴费年份',
    pay_month     INT            NOT NULL COMMENT '缴费月份(1-12)',
    rent          DECIMAL(10,2)  NULL DEFAULT 0.00 COMMENT '房租（元）',
    utilities     DECIMAL(10,2)  NULL DEFAULT 0.00 COMMENT '水电天然气（元）',
    property_fee  DECIMAL(10,2)  NULL DEFAULT 0.00 COMMENT '物业费（元）',
    status        INT            NOT NULL DEFAULT 0 COMMENT '缴费状态：0-未缴 1-已缴',
    create_time   DATETIME       NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    CONSTRAINT fk_payment_resident FOREIGN KEY (resident_id) REFERENCES resident(resident_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='缴费记录表';

-- ============================================
-- 初始化数据
-- ============================================

-- 默认管理员账号（密码 admin123 的 MD5 值）
INSERT INTO user (username, pwd, real_name, role, status, approval_status) VALUES
('admin', '0192023a7bbd73250516f069df18b500', '系统管理员', 1, 1, 1);

INSERT INTO admin (user_id, name, phone) VALUES
(1, '系统管理员', '13800000000');

-- 测试楼栋数据
INSERT INTO building (building_name, address, status) VALUES
('1栋', '小区东侧', 1),
('2栋', '小区西侧', 1),
('3栋', '小区南侧', 1);

-- 示例缴费记录（需先注册住户并关联resident表后才有数据）
-- INSERT INTO payment (resident_id, pay_year, pay_month, rent, utilities, property_fee, status) VALUES
-- (1, 2026, 1, 1500.00, 320.50, 200.00, 1),
-- (1, 2026, 2, 1500.00, 298.00, 200.00, 1),
-- (1, 2026, 3, 1500.00, 345.20, 200.00, 0),
-- (1, 2026, 4, 1500.00, 310.00, 200.00, 0);

-- ============================================
-- 数据库迁移（已有数据库执行以下语句即可，无需重建）
-- ============================================

-- v1.1: 添加住户类型字段
-- ALTER TABLE resident ADD COLUMN resident_type TINYINT NOT NULL DEFAULT 2 COMMENT '住户类型：1-户主 2-成员' AFTER check_time;

-- v1.2: 添加缴费记录表（已包含在 CREATE TABLE IF NOT EXISTS 中）

-- v1.3: 添加管理员审批状态字段
-- ALTER TABLE user ADD COLUMN approval_status TINYINT NOT NULL DEFAULT 1 COMMENT '审批状态：0-待审批 1-已通过 2-已拒绝' AFTER status;
-- UPDATE user SET approval_status = 1 WHERE role = 1;

-- v1.4: 添加审批人和审批时间字段
-- ALTER TABLE user ADD COLUMN approved_by INT NULL COMMENT '审批人用户ID' AFTER approval_status;
-- ALTER TABLE user ADD COLUMN approve_time DATETIME NULL COMMENT '审批时间' AFTER approved_by;

-- v1.5: 住户表 user_id 改为可空（管理员手动新增的住户无需关联账号）
ALTER TABLE resident MODIFY COLUMN user_id INT NULL COMMENT '关联用户ID（管理员手动新增可为空）';


