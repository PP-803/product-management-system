-- =========================
-- 0. 创建数据库并使用
-- =========================
CREATE DATABASE IF NOT EXISTS springbootdata DEFAULT CHARSET utf8mb4;
USE springbootdata;

-- =========================
-- 1. 清理旧表（避免约束冲突）
--    注意顺序：先删关联表，再删主表
-- =========================
DROP TABLE IF EXISTS sys_user_role;
DROP TABLE IF EXISTS sys_product;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;

-- =========================
-- 2. 建表
-- =========================

-- 用户表
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1
);

-- 角色表
CREATE TABLE sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_code VARCHAR(50) NOT NULL UNIQUE,   -- 如 ROLE_ADMIN / ROLE_USER
    role_name VARCHAR(50) NOT NULL           -- 展示名，比如 管理员 / 普通用户
);

-- 商品表
CREATE TABLE sys_product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL,
    status TINYINT(1) NOT NULL DEFAULT 1,    -- 1=在售 0=下架
    description VARCHAR(255)
);

-- 用户角色关联表（外键依赖 sys_user / sys_role）
CREATE TABLE sys_user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user(id),
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role(id)
);

-- =========================
-- 3. 初始化基础数据
-- =========================

-- 3.1 角色数据
INSERT INTO sys_role (role_code, role_name) VALUES
('ROLE_ADMIN', '管理员'),
('ROLE_USER',  '普通用户');

-- 3.2 用户数据
-- 统一登录密码：123456
-- 使用 BCrypt 加密后的密码（适配 Spring Security BCryptPasswordEncoder）
-- 你可以在代码里用 new BCryptPasswordEncoder().matches("123456", 上面这串) 验证为 true
INSERT INTO sys_user (username, password, email, enabled) VALUES
('admin', '$2b$12$gKcVtjrjnOr59aFg0whXSOHVMeUnGBwiOHn48CH.91trMv8RumHni', 'admin@qq.com', 1),
('tom',   '$2b$12$gKcVtjrjnOr59aFg0whXSOHVMeUnGBwiOHn48CH.91trMv8RumHni', 'tom@gmail.com', 1),
('lily',  '$2b$12$gKcVtjrjnOr59aFg0whXSOHVMeUnGBwiOHn48CH.91trMv8RumHni', 'lily@outlook.com', 1);

-- 3.3 用户-角色绑定
-- admin: ADMIN + USER
-- tom、lily: USER
INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id
FROM sys_user u, sys_role r
WHERE u.username = 'admin' AND r.role_code = 'ROLE_ADMIN';

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id
FROM sys_user u, sys_role r
WHERE u.username = 'admin' AND r.role_code = 'ROLE_USER';

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id
FROM sys_user u, sys_role r
WHERE u.username = 'tom' AND r.role_code = 'ROLE_USER';

INSERT INTO sys_user_role (user_id, role_id)
SELECT u.id, r.id
FROM sys_user u, sys_role r
WHERE u.username = 'lily' AND r.role_code = 'ROLE_USER';

-- 3.4 商品基础数据
INSERT INTO sys_product (name, price, stock, status, description) VALUES
('Macbook Pro 14',      12999.00, 20, 1, '苹果高性能笔记本电脑'),
('ThinkPad X1 Carbon',   8999.00, 15, 1, '轻薄商务本旗舰'),
('iPhone 15 Pro',        7999.00, 50, 1, 'A17仿生芯片，全新钛金属设计'),
('Redmi K70 Pro',        3299.00, 80, 1, '骁龙8Gen3 性价比机型'),
('华为 Mate60',          6999.00, 30, 1, '5G回归，XMAGE 影像系统'),
('AirPods Pro 2',        1899.00, 100, 1, '主动降噪，空间音频耳机');
