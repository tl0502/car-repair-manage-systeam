-- 03_seed_data.sql
-- 初始数据（账号密码请使用应用初始化器创建的 BCrypt 数据）

USE car_repair_db;

INSERT INTO part(part_code, part_name, unit_price, stock_qty, min_stock)
VALUES
('P001', '机油滤芯', 45.00, 50, 10),
('P002', '空气滤芯', 68.00, 40, 8),
('P003', '刹车片套装', 320.00, 20, 5),
('P004', '火花塞', 85.00, 60, 15)
ON DUPLICATE KEY UPDATE
part_name = VALUES(part_name),
unit_price = VALUES(unit_price),
stock_qty = VALUES(stock_qty),
min_stock = VALUES(min_stock);

INSERT INTO customer(name, phone, address)
VALUES
('张三', '13800000001', '哈尔滨市南岗区XX路1号'),
('李四', '13800000002', '哈尔滨市道里区XX路2号'),
('王五', '13800000003', '哈尔滨市香坊区XX路3号')
ON DUPLICATE KEY UPDATE
address = VALUES(address);

INSERT INTO vehicle(customer_id, plate_no, vin, brand, model, manufacture_year)
VALUES
(1, '黑A12345', 'VIN00000000000001', 'Toyota', 'Corolla', 2021),
(2, '黑A67890', 'VIN00000000000002', 'Honda', 'Civic', 2020),
(3, '黑A55667', 'VIN00000000000003', 'Volkswagen', 'Sagitar', 2019)
ON DUPLICATE KEY UPDATE
brand = VALUES(brand),
model = VALUES(model),
manufacture_year = VALUES(manufacture_year);
