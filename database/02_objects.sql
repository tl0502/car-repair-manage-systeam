-- 02_objects.sql
-- 视图、存储过程、触发器

USE car_repair_db;

DROP VIEW IF EXISTS v_order_settlement;
CREATE VIEW v_order_settlement AS
SELECT
    o.id AS order_id,
    o.order_no,
    o.status,
    o.created_at,
    c.name AS customer_name,
    c.phone AS customer_phone,
    v.plate_no,
    v.brand,
    v.model,
    COALESCE(s.labor_total, 0) AS labor_total,
    COALESCE(s.part_total, 0) AS part_total,
    COALESCE(s.total_amount, 0) AS total_amount,
    s.payment_method,
    s.settled_at
FROM repair_order o
JOIN vehicle v ON o.vehicle_id = v.id
JOIN customer c ON v.customer_id = c.id
LEFT JOIN settlement s ON o.id = s.order_id;

DROP PROCEDURE IF EXISTS sp_generate_settlement;
DELIMITER $$
CREATE PROCEDURE sp_generate_settlement(
    IN p_order_id BIGINT,
    IN p_operator_id BIGINT,
    IN p_payment_method VARCHAR(30)
)
BEGIN
    DECLARE v_labor_total DECIMAL(10,2) DEFAULT 0;
    DECLARE v_part_total DECIMAL(10,2) DEFAULT 0;
    DECLARE v_exists INT DEFAULT 0;
    DECLARE v_status VARCHAR(30);

    SELECT status INTO v_status FROM repair_order WHERE id = p_order_id LIMIT 1;
    IF v_status IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'repair order not found';
    END IF;

    IF v_status = 'COMPLETED' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'order already completed';
    END IF;

    SELECT COUNT(*) INTO v_exists FROM settlement WHERE order_id = p_order_id;
    IF v_exists > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'duplicate settlement blocked';
    END IF;

    SELECT COALESCE(SUM(labor_fee), 0) INTO v_labor_total
    FROM repair_item
    WHERE order_id = p_order_id;

    SELECT COALESCE(SUM(total_price), 0) INTO v_part_total
    FROM material_issue
    WHERE order_id = p_order_id;

    INSERT INTO settlement(order_id, labor_total, part_total, total_amount, settled_by, payment_method, settled_at)
    VALUES (p_order_id, v_labor_total, v_part_total, v_labor_total + v_part_total, p_operator_id, p_payment_method, NOW());

    UPDATE repair_order
    SET status = 'COMPLETED', finished_at = NOW(), updated_at = NOW()
    WHERE id = p_order_id;

    INSERT INTO operation_log(order_id, operator_id, action, detail, created_at)
    VALUES (p_order_id, p_operator_id, 'PROC_SETTLEMENT', 'stored procedure settlement generated', NOW());
END$$
DELIMITER ;

DROP TRIGGER IF EXISTS trg_material_issue_before_insert;
DELIMITER $$
CREATE TRIGGER trg_material_issue_before_insert
BEFORE INSERT ON material_issue
FOR EACH ROW
BEGIN
    DECLARE v_stock INT;
    DECLARE v_unit_price DECIMAL(10,2);

    IF NEW.quantity <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'issue quantity must be positive';
    END IF;

    SELECT stock_qty, unit_price INTO v_stock, v_unit_price
    FROM part
    WHERE id = NEW.part_id
    LIMIT 1;

    IF v_stock IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'part not found';
    END IF;

    IF v_stock < NEW.quantity THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'insufficient stock';
    END IF;

    SET NEW.unit_price = v_unit_price;
    SET NEW.total_price = v_unit_price * NEW.quantity;
END$$
DELIMITER ;

DROP TRIGGER IF EXISTS trg_material_issue_after_insert;
DELIMITER $$
CREATE TRIGGER trg_material_issue_after_insert
AFTER INSERT ON material_issue
FOR EACH ROW
BEGIN
    UPDATE part
    SET stock_qty = stock_qty - NEW.quantity,
        updated_at = NOW()
    WHERE id = NEW.part_id;

    INSERT INTO operation_log(order_id, operator_id, action, detail, created_at)
    VALUES (NEW.order_id, NEW.operator_id, 'TRG_ISSUE_STOCK_DEDUCT', CONCAT('part=', NEW.part_id, ', qty=', NEW.quantity), NOW());
END$$
DELIMITER ;

DROP TRIGGER IF EXISTS trg_repair_order_after_update;
DELIMITER $$
CREATE TRIGGER trg_repair_order_after_update
AFTER UPDATE ON repair_order
FOR EACH ROW
BEGIN
    IF OLD.status <> NEW.status THEN
        INSERT INTO operation_log(order_id, operator_id, action, detail, created_at)
        VALUES (NEW.id, NEW.adviser_id, 'TRG_ORDER_STATUS_CHANGE', CONCAT(OLD.status, ' -> ', NEW.status), NOW());
    END IF;
END$$
DELIMITER ;
