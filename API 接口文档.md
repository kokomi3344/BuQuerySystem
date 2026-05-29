# API 接口文档

## 统一返回格式

所有接口返回统一的格式：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 成功响应

```json
{
  "code": 200,
  "message": "success",
  "data": {
    // 具体数据
  }
}
```

### 错误响应

```json
{
  "code": 500,
  "message": "错误信息",
  "data": null
}
```

## 字典接口

### 获取字典列表

**接口：** `GET /api/dictionary/list`

**参数：**

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| type | String | 否 | 字典类型（app_type、query_type、status） |

**请求示例：**

```bash
curl http://localhost:8080/api/dictionary/list
curl "http://localhost:8080/api/dictionary/list?type=app_type"
```

**响应示例：**

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "type": "app_type",
      "code": "dy",
      "name": "调用",
      "createTime": 1713686400,
      "updateTime": 1713686400
    }
  ]
}
```

## 任务接口

### 创建任务

**接口：** `POST /api/task/create`

**参数：**

```json
{
  "appType": "dy",
  "queryType": "phone",
  "queryValue": "13800138000",
  "queryTime": 1713686400,
  "createUser": "admin",
  "createTime": 1713686400,
  "dispatchTime": null,
  "completeTime": null,
  "status": "pending",
  "resultCount": 0
}
```

**请求示例：**

```bash
curl -X POST http://localhost:8080/api/task/create \
  -H "Content-Type: application/json" \
  -d '{"appType":"dy","queryType":"phone","queryValue":"13800138000","queryTime":1713686400,"createUser":"admin","createTime":1713686400,"status":"pending","resultCount":0}'
```

**响应示例：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "task_id": 1,
    "status": "success"
  }
}
```

### 获取任务列表

**接口：** `GET /api/task/list`

**参数：**

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| pageNo | int | 否 | 1 | 页码 |
| pageItems | int | 否 | 10 | 每页数量 |
| appType | String | 否 | - | 应用类型 |
| status | String | 否 | - | 状态 |
| startTime | Long | 否 | - | 开始时间（时间戳） |
| endTime | Long | 否 | - | 结束时间（时间戳） |
| sortname | String | 否 | - | 排序字段 |
| sortorder | String | 否 | - | 排序方式（asc/desc） |

**请求示例：**

```bash
curl "http://localhost:8080/api/task/list?pageNo=1&pageItems=10"
curl "http://localhost:8080/api/task/list?pageNo=1&pageItems=10&appType=dy&status=completed"
```

**响应示例：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "appType": "dy",
        "queryType": "phone",
        "queryValue": "13800138000",
        "queryTime": 1713686400,
        "createUser": "admin",
        "createTime": 1713686400,
        "dispatchTime": 1713686400,
        "completeTime": 1713686400,
        "status": "completed",
        "resultCount": 10,
        "appTypeName": "调用",
        "queryTypeName": "手机号",
        "statusName": "已完成"
      }
    ],
    "page": {
      "pageNo": 1,
      "pageItems": 10,
      "totalRows": 100,
      "sortname": "create_time",
      "sortorder": "desc"
    }
  }
}
```

### 获取任务详情

**接口：** `GET /api/task/detail`

**参数：**

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| taskId | Integer | 是 | 任务 ID |

**请求示例：**

```bash
curl "http://localhost:8080/api/task/detail?taskId=1"
```

**响应示例：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "appType": "dy",
    "queryType": "phone",
    "queryValue": "13800138000",
    "queryTime": 1713686400,
    "createUser": "admin",
    "createTime": 1713686400,
    "dispatchTime": 1713686400,
    "completeTime": 1713686400,
    "status": "completed",
    "resultCount": 10,
    "appTypeName": "调用",
    "queryTypeName": "手机号",
    "statusName": "已完成"
  }
}
```

## 结果接口

### 获取结果列表

**接口：** `GET /api/result/list`

**参数：**

| 参数名 | 类型 | 必填 | 默认值 | 说明 |
| --- | --- | --- | --- | --- |
| taskId | Integer | 是 | - | 任务 ID |
| interfaceId | String | 是 | - | 接口 ID（表名后缀） |
| dataType | String | 否 | - | 数据类型（zc、dl、ql、plfb） |
| pageNo | int | 否 | 1 | 页码 |
| pageItems | int | 否 | 10 | 每页数量 |
| sortname | String | 否 | - | 排序字段 |
| sortorder | String | 否 | - | 排序方式 |

**请求示例：**

```bash
curl "http://localhost:8080/api/result/list?taskId=1&interfaceId=interface1"
curl "http://localhost:8080/api/result/list?taskId=1&interfaceId=interface1&dataType=zc&pageNo=1&pageItems=10"
```

**响应示例：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "taskId": 1,
        "interfaceId": "interface1",
        "dataType": "zc",
        "field1": "转成信息 1",
        "field2": "数据值 1",
        "field3": "状态 1",
        "field4": "时间 1",
        "field5": "备注 1",
        "createTime": 1713686400
      }
    ],
    "page": {
      "pageNo": 1,
      "pageItems": 10,
      "totalRows": 50,
      "sortname": "create_time",
      "sortorder": "desc"
    }
  }
}
```

### 获取结果详情

**接口：** `GET /api/result/detail`

**参数：**

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| taskId | Integer | 是 | 任务 ID |
| interfaceId | String | 是 | 接口 ID |
| resultId | Integer | 是 | 结果 ID |

**请求示例：**

```bash
curl "http://localhost:8080/api/result/detail?taskId=1&interfaceId=interface1&resultId=1"
```

**响应示例：**

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "taskId": 1,
    "interfaceId": "interface1",
    "dataType": "zc",
    "field1": "转成信息 1",
    "field2": "数据值 1",
    "field3": "状态 1",
    "field4": "时间 1",
    "field5": "备注 1",
    "createTime": 1713686400
  }
}
```

## 错误码说明

| 错误码 | 说明 |
| --- | --- |
| 200 | 成功 |
| 500 | 系统错误 |
| 400 | 参数错误 |
| 404 | 资源不存在 |

## 时间戳说明

所有时间字段使用时间戳（BIGINT）存储，单位为秒。

示例：
- 2026-04-21 10:00:00 对应的时间戳约为 1776754000

前端展示时需要将时间戳转换为可读格式。