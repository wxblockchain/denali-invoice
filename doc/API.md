# Denali Invoice 接口说明

默认服务地址：`http://localhost:9089`（端口可通过 `server.port` 修改）。

## 鉴权说明

- Web 管理接口（如 `/access/**`、`/statistics/**`）通过 Spring Security 表单登录保护，需先使用管理员账号登录获取会话。
- `/invoice/**` 在 Spring Security 中配置了放行，其中查验与 OCR 接口通过请求体中的 `accessKey` 进行业务鉴权（64 位 Key，由后台生成）。请勿将服务直接暴露到不可信公网。

## 1. 接入 Key 管理

### 查询 Key 列表

- 请求：`POST /access/key/list`
- 鉴权：后台登录会话
- 响应示例：

```json
{
  "data": [
    {
      "id": 1,
      "serviceName": "example-service",
      "accessKey": "replace-with-generated-key",
      "status": "1"
    }
  ]
}
```

### 创建 Key

- 请求：`POST /access/key/create`
- 鉴权：后台登录会话

```json
{
  "serviceName": "example-service"
}
```

### 作废/删除 Key

- 请求：`POST /access/key/delete`
- 鉴权：后台登录会话

```json
{
  "id": 1
}
```

## 2. 发票查验

### 单张查验

- 请求：`POST /invoice/check`
- Content-Type：`application/json`

```json
{
  "invoiceCode": "1100000000",
  "invoiceNumber": "00000000",
  "billingDate": "2024-01-01",
  "totalAmount": "100.00",
  "checkCode": "000000",
  "accessKey": "replace-with-your-access-key"
}
```

字段说明：

| 字段 | 类型 | 必填 | 说明 |
|---|---|---|---|
| `invoiceCode` | String | 视票种 | 发票代码 |
| `invoiceNumber` | String | 是 | 发票号码 |
| `billingDate` | String | 是 | 开票日期，格式 `YYYY-MM-DD` |
| `totalAmount` | String | 视票种 | 金额（部分票种必填） |
| `checkCode` | String | 视票种 | 校验码后 6 位（部分票种必填） |
| `accessKey` | String | 是 | 后台生成的服务密钥 |

### 批量查验

- 请求：`POST /invoice/checkList`
- 请求体：上述查验请求对象的 JSON 数组。

### 合合通道查验

- 请求：`POST /invoice/hehe/check`
- 请求字段：`invoiceCode`、`invoiceNo`、`invoiceDate`、`invoiceSum`、`verifyCode`。

## 3. 发票 OCR 识别

### 供应商 SDK OCR

- 请求：`POST /invoice/ocr`

```json
{
  "invoiceBase64Str": "<图片或PDF的Base64编码>",
  "fileName": "invoice.png",
  "accessKey": "replace-with-your-access-key"
}
```

### 合合 OCR

- 同步识别：`POST /invoice/hehe/ocr`，请求字段 `invoiceBase64Str`。
- 异步识别：`POST /invoice/async/ocr`，请求字段 `invoiceBase64Str`，返回任务 ID（`data` 为 Long）。
- 查询异步结果：`POST /invoice/async/ocr-result`，请求体：

```json
{
  "taskIdList": [12345]
}
```

## 4. 用量统计

以下接口均需后台登录会话：

- `POST /statistics/billable/dashboard`：计费统计看板数据
- `POST /statistics/count/dashboard`：调用次数统计看板数据
