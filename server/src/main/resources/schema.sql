-- ========================================
-- H2数据库初始化脚本
-- ========================================

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid VARCHAR(64),
    union_id VARCHAR(64),
    nickname VARCHAR(64),
    avatar VARCHAR(255),
    phone VARCHAR(11),
    password VARCHAR(128),
    gender INT DEFAULT 0,
    birthday VARCHAR(10),
    status INT DEFAULT 1,
    last_login_time VARCHAR(20),
    last_login_ip VARCHAR(64),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 分类表
CREATE TABLE IF NOT EXISTS t_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(64) NOT NULL,
    parent_id BIGINT DEFAULT 0,
    level INT DEFAULT 1,
    icon VARCHAR(255),
    sort INT DEFAULT 0,
    status INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 商品表
CREATE TABLE IF NOT EXISTS t_product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    category_id BIGINT NOT NULL,
    name VARCHAR(128) NOT NULL,
    subtitle VARCHAR(255),
    main_image VARCHAR(255),
    sub_images TEXT,
    detail TEXT,
    price DECIMAL(10,2) NOT NULL,
    original_price DECIMAL(10,2),
    stock INT DEFAULT 0,
    sales INT DEFAULT 0,
    unit VARCHAR(16),
    sort INT DEFAULT 0,
    status INT DEFAULT 1,
    is_hot INT DEFAULT 0,
    is_new INT DEFAULT 0,
    is_recommend INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 购物车表
CREATE TABLE IF NOT EXISTS t_cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT DEFAULT 1,
    selected INT DEFAULT 1,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 地址表
CREATE TABLE IF NOT EXISTS t_address (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    receiver VARCHAR(64) NOT NULL,
    phone VARCHAR(11) NOT NULL,
    province VARCHAR(32),
    city VARCHAR(32),
    district VARCHAR(32),
    address VARCHAR(255) NOT NULL,
    is_default INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 订单表
CREATE TABLE IF NOT EXISTS t_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    address_id BIGINT,
    receiver VARCHAR(64),
    receiver_phone VARCHAR(11),
    receiver_address VARCHAR(255),
    total_amount DECIMAL(10,2),
    freight_amount DECIMAL(10,2) DEFAULT 0,
    pay_amount DECIMAL(10,2),
    pay_type INT,
    pay_time VARCHAR(20),
    status INT DEFAULT 0,
    delivery_time VARCHAR(20),
    receive_time VARCHAR(20),
    remark VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 订单商品表
CREATE TABLE IF NOT EXISTS t_order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(64) NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(128),
    product_image VARCHAR(255),
    price DECIMAL(10,2),
    quantity INT,
    total_amount DECIMAL(10,2),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 初始化分类数据
INSERT INTO t_category (name, parent_id, level, icon, sort, status) VALUES
('防盗标签', 0, 1, '🏷️', 1, 1),
('防盗扣', 0, 1, '🔒', 2, 1),
('防盗器', 0, 1, '📡', 3, 1),
('耗材配件', 0, 1, '🔧', 4, 1);

-- 初始化商品数据（使用真实图片URL）
INSERT INTO t_product (category_id, name, subtitle, main_image, price, original_price, stock, sales, unit, status, is_hot, is_new, is_recommend) VALUES
(1, 'RFID防盗标签 50x50mm', '高灵敏度RFID标签，检测率99.5%', 'https://images.unsplash.com/photo-1586953208448-b95a79798f07?w=400', 0.15, 0.20, 100000, 5000, '个', 1, 1, 0, 1),
(1, 'RFID防盗标签 30x30mm', '小型RFID标签，精准识别', 'https://images.unsplash.com/photo-1563013544-824ae1b704d3?w=400', 0.10, 0.15, 80000, 3000, '个', 1, 1, 1, 1),
(1, '声磁标签 AM-58KHz', '抗干扰声磁标签，稳定可靠', 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400', 0.25, 0.35, 30000, 1500, '个', 1, 1, 0, 1),
(2, '普通防盗扣 圆形', '经典圆形防盗扣，坚固耐用', 'https://images.unsplash.com/photo-1558346490-a72e53ae2d4f?w=400', 1.50, 2.00, 20000, 1200, '个', 1, 1, 0, 1),
(2, '磁性防盗扣 强磁型', '超强磁性防盗扣，不易脱落', 'https://images.unsplash.com/photo-1581092918056-0c4c3acd3789?w=400', 3.50, 4.50, 10000, 500, '个', 1, 0, 1, 1),
(2, '酒瓶防盗扣', '专用酒瓶防盗扣，适配多瓶型', 'https://images.unsplash.com/photo-1510812431401-41d2bd2722f3?w=400', 5.00, 6.50, 5000, 300, '个', 1, 0, 1, 1),
(3, 'RFID防盗检测门', '智能检测系统，检测率99.5%', 'https://images.unsplash.com/photo-1558618047-3c8c76ca7d13?w=400', 8500.00, 9800.00, 50, 20, '套', 1, 0, 0, 1),
(3, '声磁检测门', 'AM声磁检测系统，抗干扰强', 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400', 12000.00, 15000.00, 30, 10, '套', 1, 0, 0, 1),
(4, '防盗扣取扣器', '强磁取扣器，快速取扣', 'https://images.unsplash.com/photo-1572981779307-38b8cabb2407?w=400', 85.00, 120.00, 500, 200, '个', 1, 1, 0, 1),
(4, '防盗标签检测仪', '手持式检测仪，便携高效', 'https://images.unsplash.com/photo-1581091226825-a6a2a5aee158?w=400', 280.00, 350.00, 200, 80, '台', 1, 0, 1, 1);

-- 初始化管理员账号（密码：123456）
INSERT INTO t_user (phone, password, nickname, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '管理员', 1);

-- 初始化测试用户
INSERT INTO t_user (phone, password, nickname, avatar, gender, status) VALUES
('13800138001', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200', 1, 1);

-- 初始化测试地址
INSERT INTO t_address (user_id, receiver, phone, province, city, district, address, is_default) VALUES
(2, '张三', '13800138001', '广东省', '深圳市', '南山区', '科技园路100号', 1);
