# 04 API 接口设计

## 1. 统一约定

- 基础路径：`/api`
- 鉴权方式：`Authorization: Bearer <token>`
- 返回结构：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

## 2. 认证接口

### `POST /api/auth/login`
- 说明：用户登录
- 入参：`username`、`password`
- 出参：`token`、`username`、`fullName`、`role`

## 3. 客户与车辆接口

### `GET /api/customers`
- 角色：`ADMIN`、`SERVICE_ADVISOR`

### `POST /api/customers`
- 角色：`ADMIN`、`SERVICE_ADVISOR`

### `GET /api/vehicles`
- 角色：`ADMIN`、`SERVICE_ADVISOR`、`TECHNICIAN`

### `POST /api/vehicles`
- 角色：`ADMIN`、`SERVICE_ADVISOR`

## 4. 配件接口

### `GET /api/parts`
- 角色：`ADMIN`、`SERVICE_ADVISOR`、`TECHNICIAN`、`CASHIER`

### `POST /api/parts`
- 角色：`ADMIN`、`SERVICE_ADVISOR`

### `POST /api/parts/increase-stock`
- 角色：`ADMIN`、`SERVICE_ADVISOR`

## 5. 工单接口

### `GET /api/orders`
- 角色：`ADMIN`、`SERVICE_ADVISOR`、`TECHNICIAN`、`CASHIER`

### `POST /api/orders`
- 角色：`ADMIN`、`SERVICE_ADVISOR`

### `POST /api/orders/assign`
- 角色：`ADMIN`、`SERVICE_ADVISOR`

### `POST /api/orders/items`
- 角色：`ADMIN`、`SERVICE_ADVISOR`、`TECHNICIAN`

### `POST /api/orders/issue-part`
- 角色：`ADMIN`、`SERVICE_ADVISOR`、`TECHNICIAN`

### `POST /api/orders/status`
- 角色：`ADMIN`、`SERVICE_ADVISOR`、`TECHNICIAN`

### `POST /api/orders/settle`
- 角色：`ADMIN`、`CASHIER`

### `GET /api/orders/settlement-view`
- 角色：`ADMIN`、`SERVICE_ADVISOR`、`CASHIER`、`TECHNICIAN`

### `GET /api/orders/dashboard`
- 角色：`ADMIN`、`SERVICE_ADVISOR`、`CASHIER`、`TECHNICIAN`

## 6. 典型错误码与信息

- `400`：参数校验失败、业务规则不满足（如库存不足、重复结算）。
- `401`：未登录或 Token 无效。
- `403`：无权限访问接口（Access Denied）。
- `500`：服务端异常。

## 7. 示例：结算请求

```http
POST /api/orders/settle
Authorization: Bearer <token>
Content-Type: application/json

{
  "orderId": 1001,
  "operatorId": 4,
  "paymentMethod": "WECHAT"
}
```
