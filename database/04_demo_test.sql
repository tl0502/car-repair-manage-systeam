-- 04_demo_test.sql
-- 课堂演示链路样例：建单 -> 派工 -> 加项目 -> 领料 -> 待结算 -> 结算

USE car_repair_db;

-- 1) 建单
INSERT INTO repair_order(order_no, vehicle_id, symptom, status, estimated_delivery, adviser_id)
VALUES ('RO202604250001', 1, '发动机异响', 'WAITING_RECEIVE', DATE_ADD(NOW(), INTERVAL 1 DAY), 2);

-- 2) 派工
INSERT INTO repair_assignment(order_id, technician_id, status)
VALUES (LAST_INSERT_ID(), 3, 'ASSIGNED');

-- 3) 加维修项目
INSERT INTO repair_item(order_id, item_name, labor_hours, labor_fee, remark)
VALUES
((SELECT id FROM repair_order WHERE order_no = 'RO202604250001'), '发动机检查', 2.50, 300.00, '基础诊断与拆检'),
((SELECT id FROM repair_order WHERE order_no = 'RO202604250001'), '皮带调整', 1.00, 120.00, '更换老化附件');

-- 4) 领料（触发器自动扣库存并计算金额）
INSERT INTO material_issue(order_id, part_id, quantity, operator_id)
VALUES
((SELECT id FROM repair_order WHERE order_no = 'RO202604250001'), 1, 1, 3),
((SELECT id FROM repair_order WHERE order_no = 'RO202604250001'), 4, 4, 3);

-- 5) 标记待结算
UPDATE repair_order
SET status = 'PENDING_SETTLEMENT'
WHERE order_no = 'RO202604250001';

-- 6) 结算（存储过程）
CALL sp_generate_settlement((SELECT id FROM repair_order WHERE order_no = 'RO202604250001'), 4, 'WECHAT');

-- 7) 查看视图结果
SELECT * FROM v_order_settlement WHERE order_no = 'RO202604250001';
