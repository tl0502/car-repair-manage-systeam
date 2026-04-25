-- 01_schema.sql
-- 维修信息管理系统数据库结构

CREATE DATABASE IF NOT EXISTS car_repair_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE car_repair_db;

-- 为后端应用创建账号并授权（兼容宿主机/容器等不同来源地址）
CREATE USER IF NOT EXISTS 'car_user'@'%' IDENTIFIED BY '2245163998.';
GRANT ALL PRIVILEGES ON car_repair_db.* TO 'car_user'@'%';
FLUSH PRIVILEGES;

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(30) NOT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS customer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    address VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vehicle (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    customer_id BIGINT NOT NULL,
    plate_no VARCHAR(20) NOT NULL UNIQUE,
    vin VARCHAR(30) UNIQUE,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    manufacture_year INT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vehicle_customer FOREIGN KEY (customer_id) REFERENCES customer(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS repair_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(40) NOT NULL UNIQUE,
    vehicle_id BIGINT NOT NULL,
    symptom VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    estimated_delivery DATETIME,
    started_at DATETIME,
    finished_at DATETIME,
    adviser_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle(id),
    CONSTRAINT fk_order_adviser FOREIGN KEY (adviser_id) REFERENCES sys_user(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS repair_assignment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    technician_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    assigned_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assignment_order FOREIGN KEY (order_id) REFERENCES repair_order(id),
    CONSTRAINT fk_assignment_technician FOREIGN KEY (technician_id) REFERENCES sys_user(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS repair_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    labor_hours DECIMAL(10,2) NOT NULL,
    labor_fee DECIMAL(10,2) NOT NULL,
    remark VARCHAR(255),
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES repair_order(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS part (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    part_code VARCHAR(50) NOT NULL UNIQUE,
    part_name VARCHAR(100) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    stock_qty INT NOT NULL DEFAULT 0,
    min_stock INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS material_issue (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    part_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2),
    total_price DECIMAL(10,2),
    operator_id BIGINT NOT NULL,
    issued_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_issue_order FOREIGN KEY (order_id) REFERENCES repair_order(id),
    CONSTRAINT fk_issue_part FOREIGN KEY (part_id) REFERENCES part(id),
    CONSTRAINT fk_issue_operator FOREIGN KEY (operator_id) REFERENCES sys_user(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS settlement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL UNIQUE,
    labor_total DECIMAL(10,2) NOT NULL,
    part_total DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    settled_by BIGINT NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    settled_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_settlement_order FOREIGN KEY (order_id) REFERENCES repair_order(id),
    CONSTRAINT fk_settlement_user FOREIGN KEY (settled_by) REFERENCES sys_user(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT,
    operator_id BIGINT,
    action VARCHAR(50) NOT NULL,
    detail VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_order FOREIGN KEY (order_id) REFERENCES repair_order(id),
    CONSTRAINT fk_log_operator FOREIGN KEY (operator_id) REFERENCES sys_user(id)
) ENGINE=InnoDB;

CREATE INDEX idx_order_status ON repair_order(status);
CREATE INDEX idx_order_created_at ON repair_order(created_at);
CREATE INDEX idx_issue_order ON material_issue(order_id);
CREATE INDEX idx_item_order ON repair_item(order_id);
CREATE INDEX idx_vehicle_customer ON vehicle(customer_id);
