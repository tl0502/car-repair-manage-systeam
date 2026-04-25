# 维修信息管理系统（课程项目标准版）

本仓库按课程文档要求实现：`Java Web 前后端分离`、`MySQL`、并包含 `视图 + 存储过程 + 触发器`。

## 1. 项目结构

- `backend`：Spring Boot + MyBatis-Plus + JWT
- `frontend`：Vue3 + Element Plus
- `database`：建表、数据库对象、演示数据、联调脚本
- `课程需求`：原始课程文档

## 2. 数据库配置（课程要求账号）

后端默认连接：

- Host: `127.0.0.1`
- Port: `3312`
- Database: `car_repair_db`
- Username: `car_user`
- Password: `2245163998.`

## 3. 快速启动

### 3.1 初始化数据库

按顺序执行：

1. `database/01_schema.sql`
2. `database/02_objects.sql`
3. `database/03_seed_data.sql`

如果数据库之前已经初始化过，且启动后端报错 `Access denied for user 'car_user'`，请额外执行：

```sql
CREATE USER IF NOT EXISTS 'car_user'@'%' IDENTIFIED BY '2245163998.';
ALTER USER 'car_user'@'%' IDENTIFIED BY '2245163998.';
GRANT ALL PRIVILEGES ON car_repair_db.* TO 'car_user'@'%';
FLUSH PRIVILEGES;
```

### 3.2 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端地址：`http://127.0.0.1:8080`
Swagger：`http://127.0.0.1:8080/swagger-ui/index.html`

系统会自动初始化默认用户（若 `sys_user` 为空）：

- `admin / Admin@123`（管理员）
- `advisor / Advisor@123`（接待员）
- `tech / Tech@123`（技师）
- `cashier / Cashier@123`（收银员）

### 3.3 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端地址：`http://127.0.0.1:5173`

## 4. 课程要求对应清单

- 功能模块：客户/车辆档案、工单、派工、维修项目、配件库存、领料、结算、统计、权限
- 状态流转：`WAITING_RECEIVE -> REPAIRING -> PENDING_SETTLEMENT -> COMPLETED`
- 数据库对象：
  - 视图：`v_order_settlement`
  - 存储过程：`sp_generate_settlement`
  - 触发器：`trg_material_issue_before_insert`、`trg_material_issue_after_insert`、`trg_repair_order_after_update`
- 数据一致性：库存不足拦截、重复结算拦截、越权接口拦截

## 5. 验证脚本

- 演示链路 SQL：`database/04_demo_test.sql`
- 可用于答辩展示：建单 -> 派工 -> 领料 -> 完工结算 -> 查询视图

## 6. 报告准备建议

可按以下章节组织（不少于 3000 字）：

1. 引言
2. 需求分析与总体设计
3. 数据库设计（ER、关系模式、范式）
4. 系统实现（前后端+关键 SQL）
5. 测试与结果分析
6. 总结与展望
7. 参考文献
8. 附录（关键代码与截图）

课程时间节点（按当前计划）：

- 程序验收截止：`2026-05-16`
- 报告提交截止：`2026-05-23`
