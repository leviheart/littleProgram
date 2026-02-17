-- ========================================
-- 防盗标签商城数据库初始化脚本
-- ========================================
-- 
-- 功能概述：
-- 创建数据库和所有必要的表结构
-- 包含初始数据（管理员账号、商品分类等）
-- 
-- 使用说明：
-- 1. 创建数据库：CREATE DATABASE security_tag_mall;
-- 2. 使用数据库：USE security_tag_mall;
-- 3. 执行本脚本
-- 
-- @author SecurityTag Team
-- @version 1.0.0
-- ========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS security_tag_mall DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE security_tag_mall;

-- ========================================
-- 用户表
-- ========================================
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    openid VARCHAR(64) COMMENT '微信openid',
    union_id VARCHAR(64) COMMENT '微信unionid',
    nickname VARCHAR(64) COMMENT '用户昵称',
    avatar VARCHAR(255) COMMENT '用户头像URL',
    phone VARCHAR(11) COMMENT '手机号',
    password VARCHAR(128) COMMENT '密码（加密存储）',
    gender TINYINT DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    birthday DATE COMMENT '生日',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    last_login_time DATETIME COMMENT '最后登录时间',
    last_login_ip VARCHAR(64) COMMENT '最后登录IP',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    UNIQUE KEY uk_openid (openid),
    UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========================================
-- 商品分类表
-- ========================================
DROP TABLE IF EXISTS t_category;
CREATE TABLE t_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(64) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    level INT DEFAULT 1 COMMENT '分类层级：1一级 2二级 3三级',
    icon VARCHAR(255) COMMENT '分类图标URL',
    sort INT DEFAULT 0 COMMENT '排序序号，越小越靠前',
    status TINYINT DEFAULT 1 COMMENT '状态：0禁用 1正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- ========================================
-- 商品表
-- ========================================
DROP TABLE IF EXISTS t_product;
CREATE TABLE t_product (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    name VARCHAR(128) NOT NULL COMMENT '商品名称',
    subtitle VARCHAR(255) COMMENT '商品副标题',
    main_image VARCHAR(255) COMMENT '主图URL',
    sub_images TEXT COMMENT '副图URLs，逗号分隔',
    detail TEXT COMMENT '商品详情（富文本）',
    price DECIMAL(10,2) NOT NULL COMMENT '销售价格',
    original_price DECIMAL(10,2) COMMENT '原价（划线价）',
    stock INT DEFAULT 0 COMMENT '库存数量',
    sales INT DEFAULT 0 COMMENT '销量',
    unit VARCHAR(16) COMMENT '单位（个、件、套等）',
    sort INT DEFAULT 0 COMMENT '排序序号',
    status TINYINT DEFAULT 1 COMMENT '状态：0下架 1上架',
    is_hot TINYINT DEFAULT 0 COMMENT '是否热销：0否 1是',
    is_new TINYINT DEFAULT 0 COMMENT '是否新品：0否 1是',
    is_recommend TINYINT DEFAULT 0 COMMENT '是否推荐：0否 1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    KEY idx_category_id (category_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ========================================
-- 购物车表
-- ========================================
DROP TABLE IF EXISTS t_cart;
CREATE TABLE t_cart (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT DEFAULT 1 COMMENT '商品数量',
    selected TINYINT DEFAULT 1 COMMENT '是否选中：0否 1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    UNIQUE KEY uk_user_product (user_id, product_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- ========================================
-- 收货地址表
-- ========================================
DROP TABLE IF EXISTS t_address;
CREATE TABLE t_address (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    receiver VARCHAR(64) NOT NULL COMMENT '收货人姓名',
    phone VARCHAR(11) NOT NULL COMMENT '收货人电话',
    province VARCHAR(32) COMMENT '省份',
    city VARCHAR(32) COMMENT '城市',
    district VARCHAR(32) COMMENT '区/县',
    address VARCHAR(255) NOT NULL COMMENT '详细地址',
    is_default TINYINT DEFAULT 0 COMMENT '是否默认：0否 1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- ========================================
-- 订单表
-- ========================================
DROP TABLE IF EXISTS t_order;
CREATE TABLE t_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(64) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    address_id BIGINT COMMENT '收货地址ID',
    receiver VARCHAR(64) COMMENT '收货人',
    receiver_phone VARCHAR(11) COMMENT '收货人电话',
    receiver_address VARCHAR(255) COMMENT '收货地址',
    total_amount DECIMAL(10,2) COMMENT '商品总金额',
    freight_amount DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
    pay_amount DECIMAL(10,2) COMMENT '实付金额',
    pay_type TINYINT COMMENT '支付方式：1微信 2支付宝',
    pay_time DATETIME COMMENT '支付时间',
    status TINYINT DEFAULT 0 COMMENT '订单状态：0待支付 1待发货 2待收货 3已完成 4已取消 5已退款',
    delivery_time DATETIME COMMENT '发货时间',
    receive_time DATETIME COMMENT '收货时间',
    remark VARCHAR(255) COMMENT '订单备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ========================================
-- 订单商品表
-- ========================================
DROP TABLE IF EXISTS t_order_item;
CREATE TABLE t_order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单商品ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(64) NOT NULL COMMENT '订单编号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(128) COMMENT '商品名称',
    product_image VARCHAR(255) COMMENT '商品图片',
    price DECIMAL(10,2) COMMENT '商品单价',
    quantity INT COMMENT '购买数量',
    total_amount DECIMAL(10,2) COMMENT '小计金额',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0未删除 1已删除',
    KEY idx_order_id (order_id),
    KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品表';

-- ========================================
-- 初始化数据：商品分类
-- ========================================
INSERT INTO t_category (name, parent_id, level, icon, sort, status) VALUES
('防盗标签', 0, 1, '/images/category/tag.png', 1, 1),
('防盗扣', 0, 1, '/images/category/lock.png', 2, 1),
('防盗器', 0, 1, '/images/category/device.png', 3, 1),
('耗材配件', 0, 1, '/images/category/parts.png', 4, 1);

-- 二级分类
INSERT INTO t_category (name, parent_id, level, icon, sort, status) VALUES
('RFID标签', 1, 2, NULL, 1, 1),
('AM标签', 1, 2, NULL, 2, 1),
('EM标签', 1, 2, NULL, 3, 1),
('普通防盗扣', 2, 2, NULL, 1, 1),
('磁性防盗扣', 2, 2, NULL, 2, 1),
('RFID防盗器', 3, 2, NULL, 1, 1),
('AM防盗器', 3, 2, NULL, 2, 1),
('开锁器', 4, 2, NULL, 1, 1),
('检测标签', 4, 2, NULL, 2, 1);

-- ========================================
-- 初始化数据：示例商品
-- ========================================
INSERT INTO t_product (category_id, name, subtitle, main_image, price, original_price, stock, sales, unit, status, is_hot, is_new, is_recommend) VALUES
(5, 'RFID防盗标签 50x50mm', '高灵敏度RFID标签，适用于服装、超市等', '/images/product/rfid-50.jpg', 0.15, 0.20, 100000, 5000, '个', 1, 1, 0, 1),
(5, 'RFID防盗标签 30x30mm', '小型RFID标签，适用于小件商品', '/images/product/rfid-30.jpg', 0.10, 0.15, 80000, 3000, '个', 1, 1, 1, 1),
(6, 'AM防盗标签 45x45mm', '声磁标签，适用于大型商超', '/images/product/am-45.jpg', 0.20, 0.25, 50000, 2000, '个', 1, 0, 0, 1),
(8, '普通防盗扣 圆形', '经典圆形防盗扣，坚固耐用', '/images/product/lock-round.jpg', 1.50, 2.00, 20000, 1500, '个', 1, 1, 0, 1),
(8, '普通防盗扣 方形', '方形防盗扣，防撬设计', '/images/product/lock-square.jpg', 1.80, 2.50, 15000, 800, '个', 1, 0, 1, 0),
(9, '磁性防盗扣 强磁型', '超强磁性，不易脱落', '/images/product/lock-magnetic.jpg', 3.50, 4.50, 10000, 500, '个', 1, 0, 1, 1),
(10, 'RFID防盗检测门', '高精度RFID检测系统', '/images/product/rfid-gate.jpg', 8500.00, 9800.00, 50, 20, '套', 1, 0, 0, 1),
(11, 'AM防盗检测门', '声磁检测系统，抗干扰强', '/images/product/am-gate.jpg', 12000.00, 15000.00, 30, 10, '套', 1, 0, 0, 1),
(12, '强力开锁器', '通用型防盗扣开锁器', '/images/product/unlocker.jpg', 35.00, 45.00, 500, 200, '个', 1, 1, 0, 0),
(13, '检测标签测试卡', '用于检测防盗系统灵敏度', '/images/product/test-card.jpg', 25.00, 30.00, 300, 100, '张', 1, 0, 0, 0);

-- ========================================
-- 初始化数据：测试用户（密码：123456）
-- ========================================
INSERT INTO t_user (phone, password, nickname, status) VALUES
('13800138000', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '测试用户', 1);

-- ========================================
-- 创建索引优化查询性能
-- ========================================
-- 商品表索引
CREATE INDEX idx_product_name ON t_product(name);
CREATE INDEX idx_product_hot ON t_product(is_hot, status);
CREATE INDEX idx_product_new ON t_product(is_new, status);
CREATE INDEX idx_product_recommend ON t_product(is_recommend, status);

-- 订单表索引
CREATE INDEX idx_order_create_time ON t_order(create_time);
CREATE INDEX idx_order_user_status ON t_order(user_id, status);
