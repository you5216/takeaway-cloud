-- =========================
-- Takeaway microservice schema
-- 1. Split by service, deployed on one MySQL instance.
-- 2. Every table keeps id, create_time, update_time, is_deleted.
-- 3. This is the first development-ready version.
-- =========================

CREATE DATABASE IF NOT EXISTS takeaway_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS takeaway_merchant DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS takeaway_order DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS takeaway_pay DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- =========================
-- User service database
-- =========================
USE takeaway_user;

DROP TABLE IF EXISTS user;
CREATE TABLE user (
    id BIGINT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50) DEFAULT NULL,
    phone VARCHAR(20) NOT NULL,
    avatar VARCHAR(255) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_deleted TINYINT NOT NULL DEFAULT 0
);

DROP TABLE IF EXISTS address;
CREATE TABLE address (
    id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    consignee VARCHAR(50) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    province VARCHAR(50) DEFAULT NULL,
    city VARCHAR(50) DEFAULT NULL,
    district VARCHAR(50) DEFAULT NULL,
    detail_address VARCHAR(255) NOT NULL,
    is_default TINYINT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_deleted TINYINT NOT NULL DEFAULT 0
);

-- =========================
-- Merchant service database
-- =========================
USE takeaway_merchant;

DROP TABLE IF EXISTS category;
CREATE TABLE category (
    id BIGINT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    sort INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_deleted TINYINT NOT NULL DEFAULT 0
);

DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id BIGINT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    image_url VARCHAR(255) DEFAULT NULL,
    description VARCHAR(500) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_deleted TINYINT NOT NULL DEFAULT 0
);

-- =========================
-- Order service database
-- =========================
USE takeaway_order;

DROP TABLE IF EXISTS order_info;
CREATE TABLE order_info (
    id BIGINT PRIMARY KEY,
    order_no VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    address_id BIGINT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    pay_amount DECIMAL(10,2) NOT NULL,
    status TINYINT NOT NULL DEFAULT 0,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_deleted TINYINT NOT NULL DEFAULT 0
);

DROP TABLE IF EXISTS order_detail;
CREATE TABLE order_detail (
    id BIGINT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    product_price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_deleted TINYINT NOT NULL DEFAULT 0
);

-- =========================
-- Pay service database
-- =========================
USE takeaway_pay;

DROP TABLE IF EXISTS pay_record;
CREATE TABLE pay_record (
    id BIGINT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    order_no VARCHAR(64) NOT NULL,
    pay_no VARCHAR(64) NOT NULL,
    pay_amount DECIMAL(10,2) NOT NULL,
    pay_method VARCHAR(30) DEFAULT 'MOCK',
    pay_status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    is_deleted TINYINT NOT NULL DEFAULT 0
);

-- =========================
-- Seed data
-- =========================
USE takeaway_user;
INSERT INTO user (id, username, password, nickname, phone, avatar, status, create_time, update_time, is_deleted)
VALUES
(1, 'testuser', '123456', 'Test User', '13800000000', NULL, 1, NOW(), NOW(), 0);

INSERT INTO address (id, user_id, consignee, phone, province, city, district, detail_address, is_default, create_time, update_time, is_deleted)
VALUES
(1, 1, 'Test User', '13800000000', 'Shanghai', 'Shanghai', 'Pudong', 'Software Park Building 1', 1, NOW(), NOW(), 0);

USE takeaway_merchant;
INSERT INTO category (id, name, sort, status, create_time, update_time, is_deleted)
VALUES
(1, 'Popular Meals', 1, 1, NOW(), NOW(), 0),
(2, 'Drinks', 2, 1, NOW(), NOW(), 0);

INSERT INTO product (id, category_id, name, price, stock, image_url, description, status, create_time, update_time, is_deleted)
VALUES
(1, 1, 'Spicy Chicken Rice', 18.00, 100, NULL, 'Popular set meal', 1, NOW(), NOW(), 0),
(2, 1, 'Beef Rice', 22.00, 100, NULL, 'Signature beef meal', 1, NOW(), NOW(), 0),
(3, 2, 'Cola', 4.00, 200, NULL, 'Cold drink', 1, NOW(), NOW(), 0);
