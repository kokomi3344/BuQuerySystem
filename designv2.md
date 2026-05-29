# 综合查询系统设计文档 v2.0

## 1. 系统概述

### 1.1 系统目标
构建一个多资源综合查询系统，支持用户输入单个查询值，选择多个资源进行并行查询，结果动态展示。

### 1.2 核心流程
```
用户输入查询值 → 选择资源(如3个) → 创建任务（含xsp_user用户信息）→ 生成参数记录 → 生成指令记录 
→ 后台轮询处理 → 请求第三方接口 → 动态入库 → 更新状态 → 结果页动态展示
```

### 1.3 技术栈
- **后端**: Spring Boot 2.7.15 + JDK 1.8
- **数据库**: PostgreSQL 15
- **前端**: 原生 HTML + CSS + JavaScript + jQuery 3.6.0 + fh-ui
- **日志**: Log4j2
- **构建工具**: Maven

### 1.4 业务类型说明
系统支持以下业务类型（app_type）：
- `app_query`: 应用综合查询
- `dy`: 调用查询
- `batch_query`: 批量查询
- 其他自定义业务类型

## 2. 数据库设计

### 2.1 任务表（task）

| 字段名 | 数据类型 | 描述 | 约束 |
| --- | --- | --- | --- |
| task_id | INT | 任务 ID(自增序列) | PRIMARY KEY |
| app_type | VARCHAR(20) | 业务类型编码（如：app_query、dy、batch_query 等） | NOT NULL |
| task_name | VARCHAR(100) | 任务名称（查询类型_查询值_时间戳） | NOT NULL |
| query_type | VARCHAR(20) | 查询类型编码 | NULL |
| query_value | VARCHAR(255) | 查询值 | NULL |
| status | VARCHAR(20) | 任务状态（pending 待执行/running 执行中/completed 执行完成/failed 执行失败/stopped 已停止） | NOT NULL, DEFAULT 'pending' |
| total_result_count | INT | 结果总数（各指令结果相加） | DEFAULT 0 |
| start_time | BIGINT | 开始执行时间（任务下发时间） | NULL |
| end_time | BIGINT | 结束时间（任务结束时间） | NULL |
| remark | TEXT | 备注 | NULL |
| create_user | VARCHAR(50) | 创建用户 | NOT NULL |
| create_time | BIGINT | 创建时间（时间戳，秒） | NOT NULL |
| update_user | VARCHAR(50) | 更新用户 | NULL |
| update_time | BIGINT | 更新时间（时间戳，秒） | NULL |
| delete_flag | INT | 删除状态（0 未删除/1 已删除） | NOT NULL, DEFAULT 0 |
| xsp_user | TEXT | 用户信息（JSON 格式，包含 appname、iscase、appid、deptcode、cert、caseno、areacode、realname、deptname 等） | NULL |

**索引**:
- INDEX idx_task_status ON task(status)
- INDEX idx_task_app_type ON task(app_type)
- INDEX idx_task_create_time ON task(create_time)
- INDEX idx_task_create_user ON task(create_user)

**字段说明**:
- `xsp_user`: 用户信息JSON，示例：`{"appname":"测试应用","iscase":"true","appid":"APP001","deptcode":"DEPT001","cert":"110101199001011234","caseno":"CASE1777280226504","areacode":"AREA001","realname":"测试用户","deptname":"测试部门"}`
- `app_type`: 业务类型，实际使用包括：app_query（应用综合查询）、dy（调用）、batch_query（批量查询）等

### 2.2 任务参数表（task_param）

| 字段名 | 数据类型 | 描述 | 约束 |
| --- | --- | --- | --- |
| param_id | INT | 参数 ID(自增序列) | PRIMARY KEY |
| task_id | INT | 任务 ID | NOT NULL |
| resource_code | VARCHAR(50) | 资源编码 | NOT NULL |
| query_id | VARCHAR(50) | 查询 ID（1 对多查询关联） | NOT NULL |
| query_type | VARCHAR(20) | 查询类型编码 | NOT NULL |
| query_value | VARCHAR(255) | 查询值 | NOT NULL |
| start_time | BIGINT | 查询开始时间 | NULL |
| end_time | BIGINT | 查询结束时间 | NULL |
| create_time | BIGINT | 创建时间 | NOT NULL |

**说明**:
- 一个任务选择 N 个资源，则生成 N 条参数记录
- `resource_code`: 关联资源表
- `query_id`: 查询 ID，格式为 `Q` + 时间戳（毫秒）或简化为数字字符串，如 `Q20260423001` 或 `1`，用于关联同一批次的查询任务。同一任务下所有资源的 query_id 相同，便于追踪和管理。

### 2.3 任务指令表（task_command）

| 字段名 | 数据类型 | 描述 | 约束 |
| --- | --- | --- | --- |
| op_id | INT | 指令 ID(自增序列，唯一标识，从2026999开始自增) | PRIMARY KEY |
| task_id | INT | 任务 ID | NOT NULL |
| query_id | VARCHAR(50) | 查询ID（与task_param.query_id一致） | NULL |
| resource_code | VARCHAR(50) | 资源编码 | NOT NULL |
| request_param | TEXT | 实际请求参数（JSON格式） | NULL |
| status | VARCHAR(20) | 状态（pending待执行/running执行中/success成功/failed失败/stopped已停止） | NOT NULL, DEFAULT 'pending' |
| result_count | INT | 结果条数 | DEFAULT 0 |
| dispatch_time | BIGINT | 下达时间 | NULL |
| start_time | BIGINT | 开始执行时间 | NULL |
| complete_time | BIGINT | 完成时间 | NULL |
| error_msg | TEXT | 失败原因 | NULL |
| remark | TEXT | 备注（用于存储关联的param_id列表） | NULL |
| create_user | VARCHAR(50) | 创建用户 | NOT NULL |
| create_time | BIGINT | 创建时间（时间戳，秒） | NOT NULL |
| update_user | VARCHAR(50) | 更新用户 | NULL |
| update_time | BIGINT | 更新时间（时间戳，秒） | NULL |
| delete_flag | INT | 删除状态（0未删除/1已删除） | NOT NULL, DEFAULT 0 |
| param_id | VARCHAR(50) | 参数ID（关联task_param.param_id，多个用逗号分隔） | NULL |

**索引**:
- INDEX idx_task_command_task_id ON task_command(task_id)
- INDEX idx_task_command_query_id ON task_command(query_id)
- INDEX idx_task_command_resource_code ON task_command(resource_code)
- INDEX idx_task_command_status ON task_command(status)

**字段说明**:
- `param_id`: 参数ID，类型为VARCHAR(50)，支持存储多个param_id（用逗号分隔），便于追溯参数来源
- `query_id`: 查询ID，与task_param.query_id一致，用于同一批次查询关联
- `resource_code`: 资源编码，关联resource表
- `request_param`: 实际请求参数JSON
- `remark`: 备注字段，实际使用中可存储关联的param_id列表（如：'57,58,59'）

**修改说明**:
- 一个任务选择N个资源，则生成N条指令记录
- 每条指令对应一个资源的查询任务
- `param_id` 为VARCHAR类型，支持存储多个参数ID（当一次查询涉及多个参数时）
- `query_id` 与 task_param 表的 query_id 保持一致，便于同一批次查询的统一管理

### 2.4 资源表（resource）

| 字段名 | 数据类型 | 描述 | 约束 |
| --- | --- | --- | --- |
| id | INT | 资源 ID(自增序列) | PRIMARY KEY |
| resource_code | VARCHAR(50) | 资源编码（唯一） | NOT NULL, UNIQUE |
| resource_name | VARCHAR(100) | 资源名称 | NOT NULL |
| api_url | VARCHAR(500) | 接口 URL | NOT NULL |
| api_method | VARCHAR(10) | 请求方法（GET/POST） | NOT NULL, DEFAULT 'POST' |
| api_remark | TEXT | 接口备注 | NULL |
| need_token | INT | 是否需要token（0否/1是） | DEFAULT 1 |
| token_url | VARCHAR(500) | 获取token的URL | NULL |
| status | INT | 状态（0禁用/1启用） | DEFAULT 1 |
| sort_order | INT | 排序 | DEFAULT 0 |
| create_user | VARCHAR(50) | 创建用户 | NULL |
| create_time | BIGINT | 创建时间（时间戳，秒） | NULL |
| update_user | VARCHAR(50) | 更新用户 | NULL |
| update_time | BIGINT | 更新时间（时间戳，秒） | NULL |
| delete_flag | INT | 删除状态（0 未删除/1 已删除） | NOT NULL, DEFAULT 0 |
| result_table | VARCHAR(64) | 结果表名（指定存储结果的表名，如：test3、test4、test5 等） | NULL |
| need_schema | INT | 是否需要 schema（0 否/1 是） | NULL |
| time_filter | SMALLINT | 是否时间筛选（0 否/1 是） | NULL |

**索引**:
- INDEX idx_resource_status ON resource(status)
- INDEX idx_resource_sort ON resource(sort_order)
- INDEX idx_resource_result_table ON resource(result_table)

**字段说明**:
- `result_table`: 结果表名，用于存储该资源的查询结果数据。可以为自定义表名（如：test3、test4、test5），无需遵循固定命名规范
- `need_schema`: 是否需要schema，用于标识接口返回数据是否需要按特定schema解析
- `need_token`: 是否需要token，默认为1（需要）

**修改说明**:
- 创建资源时可指定 `result_table`，系统会将查询结果存入该表
- 任务轮询处理时，根据资源的 `result_table` 字段决定结果入库的目标表
- 结果详情查询时，需根据参数获取对应的存储位置
- 同一个resource可以对应不同的result_table，便于灵活管理




### 2.4.1 资源参数表（resource_param）- 新增

| 字段名 | 数据类型 | 描述 | 约束 |
| --- | --- | --- | --- |
| id | INT | 主键 ID(自增序列) | PRIMARY KEY |
| resource_code | VARCHAR(50) | 资源编码 | NOT NULL |
| query_type | VARCHAR(20) | 查询类型编码（前端参数） | NOT NULL |
| api_query_type | VARCHAR(20) | 第三方接口查询类型编码 | NOT NULL |
| api_query_type_cn | VARCHAR(255) | API 参数名字 | NULL |
| is_time_field | SMALLINT | 是否时间筛选字段（0 否/1 是） | DEFAULT 0 |
| create_time | BIGINT | 创建时间（时间戳，秒） | NOT NULL |
| update_time | BIGINT | 更新时间（时间戳，秒） | NOT NULL |
| delete_flag | INT | 删除状态（0 未删除/1 已删除） | NOT NULL, DEFAULT 0 |



**说明**:
- 用户输入手机号，前端参数是mobile，后台请求第三方接口参数是sein
- `query_type`: mobile
- `api_query_type`: sein
- 这里需要注意，同一个接口有多个映射关系，这个表存多条数据，甚至存在前端参数映射多条第三方接口的情况

### 2.4.3 资源业务关系表（resource_business）- 修改

| 字段名 | 数据类型 | 描述 | 约束 |
| --- | --- | --- | --- |
| id | INT | 主键ID(自增序列) | PRIMARY KEY |
| resource_code | VARCHAR(50) | 资源编码 | NOT NULL |
| business_id | INT | 关联的业务ID | NOT NULL |
| create_time | BIGINT | 创建时间（时间戳，秒） | NOT NULL |
| update_time | BIGINT | 更新时间（时间戳，秒） | NOT NULL |
| delete_flag | INT | 删除状态（0未删除/1已删除） | NOT NULL, DEFAULT 0 |

**索引**:
- INDEX idx_resource_business_code (resource_code)
- INDEX idx_resource_business_id (business_id)

**说明**:
- 资源和业务的对应关系，通过business_id关联business表
- 用户选择业务分类后，查询该表获取可用的资源列表
- 例如：选择"应用综合查询 > dy调用 > 手机号"（business_id=1），查询该表得到interface1等资源

### 2.4.2 业务表（business）- 新增

| 字段名 | 数据类型 | 描述 | 约束 |
| --- | --- | --- | --- |
| business_id | INT | 业务 ID(自增序列) | PRIMARY KEY |
| business_first | VARCHAR(20) | 业务一级编码 | NOT NULL |
| business_first_name | VARCHAR(20) | 业务一级名称 | NOT NULL |
| business_first_description | VARCHAR(128) | 业务一级描述 | NULL |
| business_first_sort | INT | 业务一级排序 | NULL |
| business_first_image | TEXT | 业务一级图片 URL | NULL |
| business_second | VARCHAR(20) | 业务二级编码 | NOT NULL |
| business_second_name | VARCHAR(20) | 业务二级名称 | NOT NULL |
| business_second_description | VARCHAR(128) | 业务二级描述 | NULL |
| business_second_sort | INT | 业务二级排序 | NULL |
| business_second_image | TEXT | 业务二级图片 URL | NULL |
| business_third | VARCHAR(20) | 业务三级编码 | NOT NULL |
| business_third_name | VARCHAR(20) | 业务三级名称 | NOT NULL |
| business_third_description | VARCHAR(128) | 业务三级描述 | NULL |
| business_third_sort | INT | 业务三级排序 | NULL |
| create_time | BIGINT | 创建时间（时间戳，秒） | NOT NULL |
| update_time | BIGINT | 更新时间（时间戳，秒） | NULL |
| delete_flag | INT | 删除状态（0 未删除/1 已删除） | NOT NULL, DEFAULT 0 |

**索引**:
- INDEX idx_business_first (business_first)
- INDEX idx_business_second (business_second)
- INDEX idx_business_third (business_third)

**说明**:
- 业务三级分类表，用于首页展示业务分类树
- business_first: 一级业务（如：app_query应用综合查询、batch_query批量查询）
- business_second: 二级业务（如：dy调用、wb旺步、ks开始、jrtt肌肉痛他）
- business_third: 三级业务（如：mobile手机号、keyword关键词、idcard身份证号）
- 排序字段控制同级业务的显示顺序
- image字段用于首页图标展示，可为空，前端给默认图标
### 2.5 资源字段元数据表（resource_field_metadata）- 新建

| 字段名 | 数据类型 | 描述 | 约束 |
| --- | --- | --- | --- |
| id | INT | 元数据ID(自增序列) | PRIMARY KEY |
| resource_code | VARCHAR(50) | 资源编码 | NOT NULL |
| field_name_en | VARCHAR(100) | 英文字段名 | NOT NULL |
| field_name_cn | VARCHAR(100) | 中文字段名 | NOT NULL |
| show_field_name | VARCHAR(100) | 展示字段名 | NOT NULL |
| show_field_en | VARCHAR(255) | 展示字段英文名 | NULL |
| field_type | VARCHAR(50) | 字段类型（varchar/int/bigint/text） | DEFAULT 'varchar' |
| field_format | VARCHAR(100) | 字段格式化规则 | NULL |
| field_format_function | VARCHAR(100) | 字段格式化函数 | NULL |
| is_display | INT | 是否展示（0否/1是） | DEFAULT 1 |
| display_order | INT | 展示排序 | DEFAULT 0 |
| create_user | VARCHAR(50) | 创建用户 | NOT NULL |
| create_time | BIGINT | 创建时间（时间戳，秒） | NOT NULL |
| update_user | VARCHAR(50) | 更新用户 | NULL |
| update_time | BIGINT | 更新时间（时间戳，秒） | NULL |
| delete_flag | INT | 删除状态（0未删除/1已删除） | NOT NULL, DEFAULT 0 |

**索引**:
- UNIQUE INDEX idx_resource_field_name (resource_code, field_name_en)
- INDEX idx_resource_field_code (resource_code)

**说明**:
- 存储第三方接口返回的字段中英文对应关系
- 控制结果页表格展示哪些字段
- 每次接口返回数据后，需要更新此表
- 定时任务（每月）爬取所有资源接口，更新元数据

### 2.7 字典表（dictionary）

| 字段名 | 数据类型 | 描述 | 约束 |
| --- | --- | --- | --- |
| id | INT | 字典ID(自增序列) | PRIMARY KEY |
| type | VARCHAR(20) | 字典类型 | NOT NULL |
| code | VARCHAR(20) | 字典编码 | NOT NULL |
| name | VARCHAR(50) | 字典名称 | NOT NULL |
| sort_order | INT | 排序 | DEFAULT 0 |
| create_user | VARCHAR(50) | 创建用户 | NULL |
| create_time | BIGINT | 创建时间（时间戳，秒） | NULL |
| update_user | VARCHAR(50) | 更新用户 | NULL |
| update_time | BIGINT | 更新时间（时间戳，秒） | NULL |
| delete_flag | INT | 删除状态（0 未删除/1 已删除） | NOT NULL, DEFAULT 0 |

**索引**:
- INDEX idx_dict_type (type)
- UNIQUE INDEX idx_dict_type_code (type, code)

**字典类型**:
- `app_type`: 应用类型
- `query_type`: 查询类型（mobile/idcard/name等）
- `task_status`: 任务状态
- `command_status`: 指令状态

## 3. 后台程序设计

### 3.1 项目结构

```
src/main/java/com/buquery/
├── app/                              # 后台程序（新增）
│   ├── TaskProcessor.java            # 任务处理器（主程序）
│   ├── TaskQueue.java                # 任务队列
│   ├── ApiClient.java                # 第三方API客户端
│   ├── TokenManager.java             # Token管理器
│   ├── ResultHandler.java            # 结果处理器
│   ├── TableManager.java             # 动态表管理器
│   ├── MetadataUpdater.java          # 元数据更新器
│   └── config/
│       └── ApiConfig.java            # API配置
├── controller/
├── service/
├── dao/
└── entity/
```

### 3.2 核心类设计

#### 3.2.1 TaskProcessor（任务处理器）

```java
/**
 * 任务处理器 - 主程序
 * 职责：轮询任务表，处理任务
 */
@Component
public class TaskProcessor {
    
    @Scheduled(fixedDelay = 5000) // 每5秒轮询一次
    public void processTasks() {
        // TODO: 实现任务轮询逻辑
        // 1. 查询待处理的任务（status=pending）
        // 2. 查询任务参数
        // 3. 查询资源信息
        // 4. 放入队列
    }
}
```

#### 3.2.2 TaskQueue（任务队列）

```java
/**
 * 任务队列
 * 职责：管理待执行的任务指令
 */
@Component
public class TaskQueue {
    
    private BlockingQueue<TaskCommand> queue = new LinkedBlockingQueue<>();
    
    public void add(TaskCommand command) {
        // TODO: 添加任务指令到队列
    }
    
    public TaskCommand take() {
        // TODO: 从队列取出任务指令
        return null;
    }
}
```

#### 3.2.3 ApiClient（第三方API客户端）

```java
/**
 * 第三方API客户端
 * 职责：请求第三方接口获取数据
 */
@Component
public class ApiClient {
    
    /**
     * 获取Token
     * TODO: 实现获取token逻辑
     */
    public String getToken(String tokenUrl) {
        // 伪代码 - 后续实现具体逻辑
        return null;
    }
    
    /**
     * 请求数据
     * TODO: 实现请求数据逻辑
     */
    public String requestData(String apiUrl, String token, Map<String, Object> params) {
        // 伪代码 - 后续实现具体逻辑
        // POST请求
        // 1. 先获取token
        // 2. 携带token请求数据
        return null;
    }
}
```

#### 3.2.4 TokenManager（Token管理器）

```java
/**
 * Token管理器
 * 职责：管理各资源的Token，缓存和刷新
 */
@Component
public class TokenManager {
    
    private Map<String, TokenInfo> tokenCache = new ConcurrentHashMap<>();
    
    /**
     * 获取资源的Token
     * TODO: 实现Token获取和缓存逻辑
     */
    public String getToken(String resourceCode) {
        // 伪代码 - 后续实现具体逻辑
        return null;
    }
    
    /**
     * 刷新Token
     */
    public void refreshToken(String resourceCode) {
        // TODO: 实现Token刷新逻辑
    }
}
```

#### 3.2.5 ResultHandler（结果处理器）

```java
/**
 * 结果处理器
 * 职责：处理接口返回的数据，动态入库
 */
@Component
public class ResultHandler {
    
    /**
     * 处理结果数据
     * TODO: 实现结果处理逻辑
     */
    public void handleResult(String resourceCode, String responseData, Integer taskId, String opId) {
        // 伪代码 - 后续实现具体逻辑
        // 1. 解析返回数据
        // 2. 提取字段元数据
        // 3. 动态创建/修改表结构
        // 4. 插入数据
        // 5. 更新元数据表
    }
}
```

#### 3.2.6 TableManager（动态表管理器）

```java
/**
 * 动态表管理器
 * 职责：动态创建和修改结果表
 */
@Component
public class TableManager {
    
    /**
     * 检查表是否存在
     */
    public boolean tableExists(String tableName) {
        // TODO: 实现表存在检查
        return false;
    }
    
    /**
     * 创建结果表
     * TODO: 实现动态建表逻辑
     */
    public void createTable(String tableName, List<FieldMetadata> fields) {
        // 伪代码 - 后续实现具体逻辑
        // CREATE TABLE result_{resource_code} (...)
    }
    
    /**
     * 修改表结构（添加新字段）
     * TODO: 实现动态修改表结构逻辑
     */
    public void alterTable(String tableName, List<FieldMetadata> newFields) {
        // 伪代码 - 后续实现具体逻辑
        // ALTER TABLE result_{resource_code} ADD COLUMN ...
    }
}
```

#### 3.2.7 MetadataUpdater（元数据更新器）

```java
/**
 * 元数据更新器
 * 职责：更新字段元数据表
 */
@Component
public class MetadataUpdater {
    
    /**
     * 更新字段元数据
     * TODO: 实现元数据更新逻辑
     */
    public void updateMetadata(String resourceCode, List<FieldMetadata> fields) {
        // 伪代码 - 后续实现具体逻辑
        // 1. 查询现有元数据
        // 2. 对比差异
        // 3. 插入/更新元数据
    }
    
    /**
     * 定时任务：每月爬取所有资源接口，更新元数据
     */
    @Scheduled(cron = "0 0 0 1 * ?") // 每月1号凌晨执行
    public void scheduledUpdate() {
        // TODO: 实现定时更新逻辑
    }
}
```

### 3.3 处理流程

```
1. TaskProcessor 定时轮询
   ↓
2. 查询 task 表（status='pending'）
   ↓
3. 查询 task_param 表（获取资源列表）
   ↓
4. 查询 keyword_resource 表（获取资源配置）
   ↓
5. 生成 task_command 记录
   ↓
6. 放入 TaskQueue 队列
   ↓
7. 从队列取出，调用 ApiClient 请求第三方接口
   ↓
8. ResultHandler 处理返回数据
   ├── TableManager 动态建表/修改表结构
   ├── 插入数据到结果表
   └── MetadataUpdater 更新元数据表
   ↓
9. 更新 task_command 表（状态、结果条数、结束时间、失败原因）
   ↓
10. 更新 task 表（总状态、结果总数）
```

### 3.4 状态流转

**任务状态（task.status）**:
```
pending（待执行）→ running（执行中）→ completed（执行完成）
                                       ↘ failed（执行失败）
                                       ↘ stopped（已停止）
```

**指令状态（task_command.status）**:
```
pending（待执行）→ running（执行中）→ success（成功）
                                       ↘ failed（失败）
                                       ↘ stopped（已停止）
```

**状态更新逻辑**:
- 任务开始执行：task.status = 'running'
- 所有指令完成：task.status = 'completed'
- 任一指令失败：task.status 保持 'running'，等待其他指令完成
- 所有指令完成（有失败）：task.status = 'completed'（部分成功）
- 结果总数 = 所有指令 result_count 之和

## 4. 前端设计

### 4.1 搜索页（search.html）

**功能**:
- 输入查询值（单个）
- 选择资源（多选，复选框）
- 选择查询类型
- 提交创建任务

**交互**:
- 选择应用类型后，加载该应用支持的资源列表
- 根据选择的查询类型，过滤支持的资源

### 4.2 结果页（result.html）- 动态展示

**布局**:
- 根据任务查询的资源数量，动态展示对应数量的表格区域
- 每个资源一个独立的表格区域
- 表格字段根据 field_metadata 表动态生成

**示例**（查询了3个资源）:
```
┌─────────────────────────────────────┐
│ 资源1 - XXX信息                      │
├─────────────────────────────────────┤
│ 表格（字段由元数据控制）              │
│ 分页组件                             │
└─────────────────────────────────────┘

┌─────────────────────────────────────┐
│ 资源2 - YYY信息                      │
├─────────────────────────────────────┤
│ 表格（字段由元数据控制）              │
│ 分页组件                             │
└─────────────────────────────────────┘

┌─────────────────────────────────────┐
│ 资源3 - ZZZ信息                      │
├─────────────────────────────────────┤
│ 暂无数据（fh-ui样式）                 │
└─────────────────────────────────────┘
```

**无数据展示**:
- 如果某个资源没有数据，显示空表格
- 使用 fh-ui 的暂无数据样式

**字段展示控制**:
- 从 field_metadata 表读取配置
- `is_display = 1` 的字段才展示
- 按 `display_order` 排序

### 4.3 任务列表页（task.html）

**功能**:
- 展示任务列表
- 显示任务状态、结果总数
- 点击查看结果详情

### 4.4 前端API

**创建任务**:
```
POST /api/task/create
Request:
{
  "appType": "app1",
  "queryType": "mobile",
  "queryValue": "13800138000",
  "resourceCodes": ["interface1", "interface2", "interface3"],
  "createUser": "admin"
}

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "taskId": 123
  }
}
```

**获取任务结果**:
```
GET /api/result/list?taskId=123

Response:
{
  "code": 200,
  "message": "success",
  "data": {
    "task": {...},
    "resources": [
      {
        "resourceCode": "interface1",
        "resourceName": "资源1",
        "resultCount": 10,
        "fields": [
          {"fieldName": "name", "fieldLabel": "姓名"},
          {"fieldName": "mobile", "fieldLabel": "手机号"}
        ],
        "data": [...]
      },
      {
        "resourceCode": "interface2",
        "resourceName": "资源2",
        "resultCount": 0,
        "fields": [...],
        "data": []
      }
    ]
  }
}
```

## 5. 后台管理设计

### 5.1 资源管理页面

**功能**:
- 资源列表（增删改查）
- 配置资源信息：
  - 资源编码、名称
  - 支持的查询类型
  - 参数映射关系
  - 接口URL
  - 是否需要Token
  - Token URL
  - 状态（启用/禁用）

### 5.2 字段元数据管理页面

**功能**:
- 按资源查看字段元数据
- 编辑字段中文名称
- 控制是否展示（is_display）
- 调整展示顺序（display_order）
- 设置字段格式化规则

### 5.3 任务监控页面

**功能**:
- 查看任务执行状态
- 查看指令执行详情
- 手动重试失败的指令
- 查看错误日志

## 6. 数据库完整SQL

### 6.1 序列创建

```sql
-- 任务表序列
CREATE SEQUENCE IF NOT EXISTS task_task_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;

-- 任务参数表序列
CREATE SEQUENCE IF NOT EXISTS task_param_param_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;

-- 任务指令表序列（从2026999开始）
CREATE SEQUENCE IF NOT EXISTS task_command_op_id_seq INCREMENT 1 MINVALUE 2026999 MAXVALUE 2147483647 START 2026999 CACHE 1;

-- 资源表序列
CREATE SEQUENCE IF NOT EXISTS resource_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;

-- 资源参数表序列
CREATE SEQUENCE IF NOT EXISTS resource_param_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;

-- 资源业务表序列
CREATE SEQUENCE IF NOT EXISTS resource_business_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;

-- 资源字段元数据表序列
CREATE SEQUENCE IF NOT EXISTS resource_field_metadata_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;

-- 字典表序列
CREATE SEQUENCE IF NOT EXISTS dictionary_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;
```

### 6.2 任务表（task）

```sql
DROP TABLE IF EXISTS task;
CREATE TABLE task (
  task_id INT PRIMARY KEY DEFAULT nextval('task_task_id_seq'::regclass),
  app_type VARCHAR(20) NOT NULL,
  task_name VARCHAR(100) NOT NULL,
  query_type VARCHAR(20),
  query_value VARCHAR(255),
  status VARCHAR(20) NOT NULL DEFAULT 'pending',
  total_result_count INT DEFAULT 0,
  start_time BIGINT,
  end_time BIGINT,
  remark TEXT,
  xsp_user TEXT,
  create_user VARCHAR(50) NOT NULL,
  create_time BIGINT NOT NULL,
  update_user VARCHAR(50),
  update_time BIGINT,
  delete_flag INT NOT NULL DEFAULT 0
);

CREATE INDEX idx_task_status ON task(status);
CREATE INDEX idx_task_app_type ON task(app_type);
CREATE INDEX idx_task_create_time ON task(create_time);
CREATE INDEX idx_task_create_user ON task(create_user);

COMMENT ON TABLE task IS '任务表';
COMMENT ON COLUMN task.task_id IS '任务ID';
COMMENT ON COLUMN task.app_type IS '业务类型编码';
COMMENT ON COLUMN task.task_name IS '任务名称';
COMMENT ON COLUMN task.query_type IS '查询类型编码';
COMMENT ON COLUMN task.query_value IS '查询值';
COMMENT ON COLUMN task.status IS '任务状态 pending待执行/running执行中/completed执行完成/failed执行失败/stopped已停止';
COMMENT ON COLUMN task.total_result_count IS '结果总数';
COMMENT ON COLUMN task.start_time IS '开始执行时间';
COMMENT ON COLUMN task.end_time IS '结束时间';
COMMENT ON COLUMN task.remark IS '备注';
COMMENT ON COLUMN task.xsp_user IS '用户信息JSON';
COMMENT ON COLUMN task.create_user IS '创建用户';
COMMENT ON COLUMN task.create_time IS '创建时间';
COMMENT ON COLUMN task.update_user IS '更新用户';
COMMENT ON COLUMN task.update_time IS '更新时间';
COMMENT ON COLUMN task.delete_flag IS '删除状态 0未删除/1已删除';
```

### 6.3 任务参数表（task_param）

```sql
DROP TABLE IF EXISTS task_param;
CREATE TABLE task_param (
  param_id INT PRIMARY KEY DEFAULT nextval('task_param_param_id_seq'::regclass),
  task_id INT NOT NULL,
  resource_code VARCHAR(50) NOT NULL,
  query_id VARCHAR(50) NOT NULL,
  query_type VARCHAR(20) NOT NULL,
  query_value VARCHAR(255) NOT NULL,
  start_time BIGINT,
  end_time BIGINT,
  create_time BIGINT NOT NULL
);

CREATE INDEX idx_task_param_task_id ON task_param(task_id);
CREATE INDEX idx_task_param_resource_code ON task_param(resource_code);
CREATE INDEX idx_task_param_query_id ON task_param(query_id);

COMMENT ON TABLE task_param IS '任务参数表';
COMMENT ON COLUMN task_param.param_id IS '参数ID';
COMMENT ON COLUMN task_param.task_id IS '任务ID';
COMMENT ON COLUMN task_param.resource_code IS '资源编码';
COMMENT ON COLUMN task_param.query_id IS '查询ID，1对多查询关联';
COMMENT ON COLUMN task_param.query_type IS '查询类型编码';
COMMENT ON COLUMN task_param.query_value IS '查询值';
COMMENT ON COLUMN task_param.start_time IS '查询开始时间';
COMMENT ON COLUMN task_param.end_time IS '查询结束时间';
COMMENT ON COLUMN task_param.create_time IS '创建时间';
```

### 6.4 任务指令表（task_command）

```sql
DROP TABLE IF EXISTS task_command;
CREATE TABLE task_command (
  op_id INT PRIMARY KEY DEFAULT nextval('task_command_op_id_seq'::regclass),
  task_id INT NOT NULL,
  query_id VARCHAR(50),
  resource_code VARCHAR(50) NOT NULL,
  request_param TEXT,
  status VARCHAR(20) NOT NULL DEFAULT 'pending',
  result_count INT DEFAULT 0,
  dispatch_time BIGINT,
  start_time BIGINT,
  complete_time BIGINT,
  error_msg TEXT,
  remark TEXT,
  create_user VARCHAR(50) NOT NULL,
  create_time BIGINT NOT NULL,
  update_user VARCHAR(50),
  update_time BIGINT,
  delete_flag INT NOT NULL DEFAULT 0,
  param_id VARCHAR(50)
);

CREATE INDEX idx_task_command_task_id ON task_command(task_id);
CREATE INDEX idx_task_command_query_id ON task_command(query_id);
CREATE INDEX idx_task_command_resource_code ON task_command(resource_code);
CREATE INDEX idx_task_command_status ON task_command(status);

COMMENT ON TABLE task_command IS '任务指令表';
COMMENT ON COLUMN task_command.op_id IS '指令ID，从2026999开始自增';
COMMENT ON COLUMN task_command.task_id IS '任务ID';
COMMENT ON COLUMN task_command.query_id IS '查询ID';
COMMENT ON COLUMN task_command.resource_code IS '资源编码';
COMMENT ON COLUMN task_command.request_param IS '实际请求参数JSON';
COMMENT ON COLUMN task_command.status IS '状态 pending待执行/running执行中/success成功/failed失败/stopped已停止';
COMMENT ON COLUMN task_command.result_count IS '结果条数';
COMMENT ON COLUMN task_command.dispatch_time IS '下达时间';
COMMENT ON COLUMN task_command.start_time IS '开始执行时间';
COMMENT ON COLUMN task_command.complete_time IS '完成时间';
COMMENT ON COLUMN task_command.error_msg IS '失败原因';
COMMENT ON COLUMN task_command.remark IS '备注，可存储关联param_id列表';
COMMENT ON COLUMN task_command.create_user IS '创建用户';
COMMENT ON COLUMN task_command.create_time IS '创建时间';
COMMENT ON COLUMN task_command.update_user IS '更新用户';
COMMENT ON COLUMN task_command.update_time IS '更新时间';
COMMENT ON COLUMN task_command.delete_flag IS '删除状态 0未删除/1已删除';
COMMENT ON COLUMN task_command.param_id IS '关联task_param.param_id，多个逗号隔开';
```

### 6.5 资源表（resource）

```sql
DROP TABLE IF EXISTS resource;
CREATE TABLE resource (
  id INT PRIMARY KEY DEFAULT nextval('resource_id_seq'::regclass),
  resource_code VARCHAR(50) NOT NULL UNIQUE,
  resource_name VARCHAR(100) NOT NULL,
  api_url VARCHAR(500) NOT NULL,
  api_method VARCHAR(10) NOT NULL DEFAULT 'POST',
  api_remark TEXT,
  need_token INT DEFAULT 1,
  token_url VARCHAR(500),
  status INT DEFAULT 1,
  sort_order INT DEFAULT 0,
  create_user VARCHAR(50) NOT NULL,
  create_time BIGINT NOT NULL,
  update_user VARCHAR(50),
  update_time BIGINT,
  delete_flag INT NOT NULL DEFAULT 0,
  result_table VARCHAR(64),
  need_schema INT
);

CREATE INDEX idx_resource_status ON resource(status);
CREATE INDEX idx_resource_sort ON resource(sort_order);
CREATE INDEX idx_resource_result_table ON resource(result_table);

COMMENT ON TABLE resource IS '资源表';
COMMENT ON COLUMN resource.id IS '资源ID';
COMMENT ON COLUMN resource.resource_code IS '资源编码';
COMMENT ON COLUMN resource.resource_name IS '资源名称';
COMMENT ON COLUMN resource.api_url IS '接口URL';
COMMENT ON COLUMN resource.api_method IS '请求方法 GET/POST';
COMMENT ON COLUMN resource.api_remark IS '接口备注';
COMMENT ON COLUMN resource.need_token IS '是否需要token 0否/1是';
COMMENT ON COLUMN resource.token_url IS '获取token的URL';
COMMENT ON COLUMN resource.status IS '状态 0禁用/1启用';
COMMENT ON COLUMN resource.sort_order IS '排序';
COMMENT ON COLUMN resource.create_user IS '创建用户';
COMMENT ON COLUMN resource.create_time IS '创建时间';
COMMENT ON COLUMN resource.update_user IS '更新用户';
COMMENT ON COLUMN resource.update_time IS '更新时间';
COMMENT ON COLUMN resource.delete_flag IS '删除状态 0未删除/1已删除';
COMMENT ON COLUMN resource.result_table IS '结果表名';
COMMENT ON COLUMN resource.need_schema IS '是否需要schema（0否/1是），默认0';
```

### 6.6 资源参数表（resource_param）

```sql
DROP TABLE IF EXISTS resource_param;
CREATE TABLE resource_param (
  id INT PRIMARY KEY DEFAULT nextval('resource_param_id_seq'::regclass),
  resource_code VARCHAR(50) NOT NULL,
  query_type VARCHAR(20) NOT NULL,
  api_query_type VARCHAR(20) NOT NULL,
  create_time BIGINT NOT NULL,
  update_time BIGINT NOT NULL,
  delete_flag INT NOT NULL DEFAULT 0
);

CREATE INDEX idx_resource_param_code ON resource_param(resource_code);
CREATE INDEX idx_resource_param_query_type ON resource_param(query_type);
CREATE UNIQUE INDEX idx_resource_param_unique ON resource_param(resource_code, query_type);

COMMENT ON TABLE resource_param IS '资源参数表';
COMMENT ON COLUMN resource_param.id IS '主键ID';
COMMENT ON COLUMN resource_param.resource_code IS '资源编码';
COMMENT ON COLUMN resource_param.query_type IS '查询类型编码（前端参数）';
COMMENT ON COLUMN resource_param.api_query_type IS '第三方接口查询类型编码';
COMMENT ON COLUMN resource_param.create_time IS '创建时间';
COMMENT ON COLUMN resource_param.update_time IS '更新时间';
COMMENT ON COLUMN resource_param.delete_flag IS '删除状态 0未删除/1已删除';
```

### 6.7 业务表（business）

```sql
DROP TABLE IF EXISTS business;
CREATE TABLE business (
  business_id INT PRIMARY KEY DEFAULT nextval('business_id_seq'::regclass),
  business_first VARCHAR(20) NOT NULL,
  business_first_name VARCHAR(20) NOT NULL,
  business_first_description VARCHAR(128),
  business_second VARCHAR(20) NOT NULL,
  business_second_name VARCHAR(20) NOT NULL,
  business_second_description VARCHAR(128),
  business_third VARCHAR(20) NOT NULL,
  business_third_name VARCHAR(20) NOT NULL,
  business_third_description VARCHAR(128),
  create_time BIGINT NOT NULL,
  update_time BIGINT NOT NULL,
  delete_flag INT NOT NULL DEFAULT 0,
  business_first_sort INT,
  business_second_sort INT,
  business_third_sort INT,
  business_first_image TEXT,
  business_second_image TEXT
);

COMMENT ON TABLE business IS '业务表';
COMMENT ON COLUMN business.business_id IS '业务ID';
COMMENT ON COLUMN business.business_first IS '业务一级编码';
COMMENT ON COLUMN business.business_first_name IS '业务一级名称';
COMMENT ON COLUMN business.business_first_description IS '业务一级描述';
COMMENT ON COLUMN business.business_second IS '业务二级编码';
COMMENT ON COLUMN business.business_second_name IS '业务二级名称';
COMMENT ON COLUMN business.business_second_description IS '业务二级描述';
COMMENT ON COLUMN business.business_third IS '业务三级编码';
COMMENT ON COLUMN business.business_third_name IS '业务三级名称';
COMMENT ON COLUMN business.business_third_description IS '业务三级描述';
COMMENT ON COLUMN business.create_time IS '创建时间';
COMMENT ON COLUMN business.update_time IS '更新时间';
COMMENT ON COLUMN business.delete_flag IS '删除状态 0未删除/1已删除';
COMMENT ON COLUMN business.business_first_sort IS '第一级别排序';
COMMENT ON COLUMN business.business_second_sort IS '第二级别排序';
COMMENT ON COLUMN business.business_third_sort IS '第三级别排序';
COMMENT ON COLUMN business.business_first_image IS '第一级别图片';
COMMENT ON COLUMN business.business_second_image IS '第二级别图片';
```

### 6.8 资源业务表（resource_business）

```sql
DROP TABLE IF EXISTS resource_business;
CREATE TABLE resource_business (
  id INT PRIMARY KEY DEFAULT nextval('resource_business_id_seq'::regclass),
  resource_code VARCHAR(50) NOT NULL,
  business_id INT NOT NULL,
  create_time BIGINT NOT NULL,
  update_time BIGINT NOT NULL,
  delete_flag INT NOT NULL DEFAULT 0
);

CREATE INDEX idx_resource_business_code ON resource_business(resource_code);
CREATE INDEX idx_resource_business_id ON resource_business(business_id);

COMMENT ON TABLE resource_business IS '资源业务表';
COMMENT ON COLUMN resource_business.id IS '主键ID';
COMMENT ON COLUMN resource_business.resource_code IS '资源编码';
COMMENT ON COLUMN resource_business.business_id IS '关联的业务ID';
COMMENT ON COLUMN resource_business.create_time IS '创建时间';
COMMENT ON COLUMN resource_business.update_time IS '更新时间';
COMMENT ON COLUMN resource_business.delete_flag IS '删除状态 0未删除/1已删除';
```

### 6.9 资源字段元数据表（resource_field_metadata）

```sql
DROP TABLE IF EXISTS resource_field_metadata;
CREATE TABLE resource_field_metadata (
  id INT PRIMARY KEY DEFAULT nextval('resource_field_metadata_id_seq'::regclass),
  resource_code VARCHAR(50) NOT NULL,
  field_name_en VARCHAR(100) NOT NULL,
  field_name_cn VARCHAR(100) NOT NULL,
  show_field_name VARCHAR(100) NOT NULL,
  field_type VARCHAR(50) DEFAULT 'varchar',
  field_format VARCHAR(100),
  field_format_function VARCHAR(100),
  is_display INT DEFAULT 1,
  display_order INT DEFAULT 0,
  create_user VARCHAR(50) NOT NULL,
  create_time BIGINT NOT NULL,
  update_user VARCHAR(50),
  update_time BIGINT,
  delete_flag INT NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX idx_resource_field_name ON resource_field_metadata(resource_code, field_name_en);
CREATE INDEX idx_resource_field_code ON resource_field_metadata(resource_code);

COMMENT ON TABLE resource_field_metadata IS '资源字段元数据表';
COMMENT ON COLUMN resource_field_metadata.id IS '元数据ID';
COMMENT ON COLUMN resource_field_metadata.resource_code IS '资源编码';
COMMENT ON COLUMN resource_field_metadata.field_name_en IS '英文字段名';
COMMENT ON COLUMN resource_field_metadata.field_name_cn IS '中文字段名';
COMMENT ON COLUMN resource_field_metadata.show_field_name IS '展示字段名';
COMMENT ON COLUMN resource_field_metadata.field_type IS '字段类型 varchar/int/bigint/text';
COMMENT ON COLUMN resource_field_metadata.field_format IS '字段格式化规则';
COMMENT ON COLUMN resource_field_metadata.field_format_function IS '字段格式化函数';
COMMENT ON COLUMN resource_field_metadata.is_display IS '是否展示 0否/1是';
COMMENT ON COLUMN resource_field_metadata.display_order IS '展示排序';
COMMENT ON COLUMN resource_field_metadata.create_user IS '创建用户';
COMMENT ON COLUMN resource_field_metadata.create_time IS '创建时间';
COMMENT ON COLUMN resource_field_metadata.update_user IS '更新用户';
COMMENT ON COLUMN resource_field_metadata.update_time IS '更新时间';
COMMENT ON COLUMN resource_field_metadata.delete_flag IS '删除状态 0未删除/1已删除';
```

### 6.9 字典表（dictionary）

```sql
DROP TABLE IF EXISTS dictionary;
CREATE TABLE dictionary (
  id INT PRIMARY KEY DEFAULT nextval('dictionary_id_seq'::regclass),
  type VARCHAR(20) NOT NULL,
  code VARCHAR(20) NOT NULL,
  name VARCHAR(50) NOT NULL,
  sort_order INT DEFAULT 0,
  create_user VARCHAR(50) NOT NULL,
  create_time BIGINT NOT NULL,
  update_user VARCHAR(50),
  update_time BIGINT,
  delete_flag INT NOT NULL DEFAULT 0
);

CREATE INDEX idx_dict_type ON dictionary(type);
CREATE UNIQUE INDEX idx_dict_type_code ON dictionary(type, code);

COMMENT ON TABLE dictionary IS '字典表';
COMMENT ON COLUMN dictionary.id IS '字典ID';
COMMENT ON COLUMN dictionary.type IS '字典类型';
COMMENT ON COLUMN dictionary.code IS '字典编码';
COMMENT ON COLUMN dictionary.name IS '字典名称';
COMMENT ON COLUMN dictionary.sort_order IS '排序';
COMMENT ON COLUMN dictionary.create_user IS '创建用户';
COMMENT ON COLUMN dictionary.create_time IS '创建时间';
COMMENT ON COLUMN dictionary.update_user IS '更新用户';
COMMENT ON COLUMN dictionary.update_time IS '更新时间';
COMMENT ON COLUMN dictionary.delete_flag IS '删除状态 0未删除/1已删除';
```

### 6.10 结果表示例（动态创建）

```sql
-- 结果表根据资源编码动态创建，命名规则由resource表的result_table字段指定
-- 例如：test3、test4、test5等，以下为实际使用的test3表结构

DROP TABLE IF EXISTS test3;
CREATE TABLE test3 (
  id INT PRIMARY KEY DEFAULT nextval('test3_id_seq'::regclass),
  task_id INT NOT NULL,
  op_id INT NOT NULL,
  address VARCHAR(255),
  updatetime BIGINT,
  remark VARCHAR(255),
  source VARCHAR(255),
  querytype VARCHAR(255),
  score BIGINT,
  field1 VARCHAR(255),
  phone VARCHAR(255),
  createtime BIGINT,
  idcard VARCHAR(255),
  name VARCHAR(255),
  queryvalue VARCHAR(255),
  field3 VARCHAR(255),
  field2 VARCHAR(255),
  field5 VARCHAR(255),
  status VARCHAR(255),
  interfacenum BIGINT,
  field4 VARCHAR(255),
  create_time BIGINT NOT NULL
);

CREATE INDEX idx_test3_task_id ON test3(task_id);
CREATE INDEX idx_test3_op_id ON test3(op_id);

-- 结果表字段说明：
-- task_id: 关联任务ID
-- op_id: 关联指令ID
-- address: 地址
-- updatetime: 更新时间（时间戳）
-- remark: 备注
-- source: 数据来源
-- querytype: 查询类型
-- score: 分数
-- field1-field5: 扩展字段
-- phone: 手机号
-- createtime: 创建时间（时间戳）
-- idcard: 身份证号
-- name: 姓名
-- queryvalue: 查询值
-- status: 状态
-- interfacenum: 接口编号
-- create_time: 记录创建时间

-- 其他结果表（test4、test5等）结构类似，根据实际接口返回数据动态调整字段
```

## 7. 测试数据SQL

### 7.1 字典数据

```sql
-- 应用类型
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('app_type', 'app1', '综合查询应用', 1, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('app_type', 'app2', '人员研判应用', 2, 'admin', 1745366400);

-- 查询类型
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'mobile', '手机号', 1, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'idcard', '身份证号', 2, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'name', '姓名', 3, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'keyword', '关键词', 4, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'mac', 'MAC地址', 5, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'imei', 'IMEI', 6, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'qq', 'QQ号', 7, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'wechat', '微信号', 8, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'email', '邮箱', 9, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('query_type', 'ip', 'IP地址', 10, 'admin', 1745366400);

-- 任务状态
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('task_status', 'pending', '待执行', 1, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('task_status', 'running', '执行中', 2, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('task_status', 'completed', '执行完成', 3, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('task_status', 'failed', '执行失败', 4, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('task_status', 'stopped', '已停止', 5, 'admin', 1745366400);

-- 指令状态
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('command_status', 'pending', '待执行', 1, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('command_status', 'running', '执行中', 2, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('command_status', 'success', '成功', 3, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('command_status', 'failed', '失败', 4, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('command_status', 'stopped', '已停止', 5, 'admin', 1745366400);

-- 业务分类
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_first', 'app_query', '应用', 1, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_second', 'call_query', '调用', 1, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_second', 'trace_query', '轨迹', 2, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_second', 'info_query', '信息', 3, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_third', 'mobile', '手机号', 1, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_third', 'idcard', '身份证号', 2, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_third', 'name', '姓名', 3, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_third', 'keyword', '关键词', 4, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_third', 'mac', 'MAC地址', 5, 'admin', 1745366400);
INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time) VALUES ('business_third', 'imei', 'IMEI', 6, 'admin', 1745366400);
```

### 7.2 资源数据

```sql
-- 资源1：手机号实名认证接口
INSERT INTO resource (resource_code, resource_name, api_url, api_method, api_remark, need_token, token_url, status, sort_order, create_user, create_time)
VALUES ('interface1', '手机号实名认证', 'http://api.example.com/v1/realname/query', 'POST', '根据手机号查询实名认证信息', 1, 'http://api.example.com/v1/auth/token', 1, 1, 'admin', 1745366400);

-- 资源2：手机号轨迹查询接口
INSERT INTO resource (resource_code, resource_name, api_url, api_method, api_remark, need_token, token_url, status, sort_order, create_user, create_time)
VALUES ('interface2', '手机号轨迹查询', 'http://api.example.com/v1/track/query', 'POST', '根据手机号查询位置轨迹信息', 1, 'http://api.example.com/v1/auth/token', 1, 2, 'admin', 1745366400);

-- 资源3：身份证综合查询接口
INSERT INTO resource (resource_code, resource_name, api_url, api_method, api_remark, need_token, token_url, status, sort_order, create_user, create_time)
VALUES ('interface3', '身份证综合查询', 'http://api.example.com/v1/idcard/query', 'POST', '根据身份证号查询综合信息', 1, 'http://api.example.com/v1/auth/token', 1, 3, 'admin', 1745366400);

-- 资源4：关键词搜索接口
INSERT INTO resource (resource_code, resource_name, api_url, api_method, api_remark, need_token, token_url, status, sort_order, create_user, create_time)
VALUES ('interface4', '关键词搜索', 'http://api.example.com/v1/keyword/search', 'POST', '根据关键词搜索相关信息', 0, NULL, 1, 4, 'admin', 1745366400);

-- 资源5：MAC地址查询接口
INSERT INTO resource (resource_code, resource_name, api_url, api_method, api_remark, need_token, token_url, status, sort_order, create_user, create_time)
VALUES ('interface5', 'MAC地址查询', 'http://api.example.com/v1/mac/query', 'POST', '根据MAC地址查询设备信息', 1, 'http://api.example.com/v1/auth/token', 1, 5, 'admin', 1745366400);
```

### 7.3 资源参数映射数据

```sql
-- interface1 支持的查询类型映射
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface1', 'mobile', 'sein', 1745366400, 1745366400);
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface1', 'name', 'xm', 1745366400, 1745366400);

-- interface2 支持的查询类型映射
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface2', 'mobile', 'phone', 1745366400, 1745366400);
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface2', 'imei', 'device_id', 1745366400, 1745366400);

-- interface3 支持的查询类型映射
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface3', 'idcard', 'sfzh', 1745366400, 1745366400);
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface3', 'name', 'realname', 1745366400, 1745366400);

-- interface4 支持的查询类型映射
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface4', 'keyword', 'kw', 1745366400, 1745366400);
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface4', 'mobile', 'sein', 1745366400, 1745366400);
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface4', 'idcard', 'sfzh', 1745366400, 1745366400);
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface4', 'qq', 'qqno', 1745366400, 1745366400);

-- interface5 支持的查询类型映射
INSERT INTO resource_param (resource_code, query_type, api_query_type, create_time, update_time) VALUES ('interface5', 'mac', 'mac_addr', 1745366400, 1745366400);
```

### 7.4 业务测试数据

```sql
-- 应用综合查询 > dy调用 > 手机号 (business_id=1)
INSERT INTO business (business_id, business_first, business_first_name, business_first_description, 
       business_second, business_second_name, business_second_description,
       business_third, business_third_name, business_third_description,
       create_time, update_time, delete_flag, business_first_sort, business_second_sort, business_third_sort)
VALUES (1, 'app_query', '应用综合查询', '', 'dy', '调用', '', 'mobile', '手机号', '', 1745366400, 1745366400, 0, 1, 1, 1);

-- 应用综合查询 > dy调用 > 关键词 (business_id=8)
INSERT INTO business VALUES (8, 'app_query', '应用综合查询', '', 'dy', '调用', '', 'keyword', '关键词', '', 1745366400, 1745366400, 0, 1, 1, 2, NULL, NULL);

-- 应用综合查询 > dy调用 > 用户id (business_id=9)
INSERT INTO business VALUES (9, 'app_query', '应用综合查询', '', 'dy', '调用', '', 'acid', '用户id', '', 1745366400, 1745366400, 0, 1, 1, 3, NULL, NULL);

-- 应用综合查询 > dy调用 > 用户账号 (business_id=10)
INSERT INTO business VALUES (10, 'app_query', '应用综合查询', '', 'dy', '调用', '', 'ac', '用户账号', '', 1745366400, 1745366400, 0, 1, 1, 4, NULL, NULL);

-- 应用综合查询 > wb旺步 > 手机号 (business_id=2)
INSERT INTO business VALUES (2, 'app_query', '应用综合查询', '', 'wb', '旺步', '', 'mobile', '手机号', '', 1745366400, 1745366400, 0, 1, 2, NULL, NULL, NULL);

-- 应用综合查询 > wb旺步 > IMEI (business_id=3)
INSERT INTO business VALUES (3, 'app_query', '应用综合查询', '', 'wb', '旺步', '', 'imei', 'IMEI', '', 1745366400, 1745366400, 0, 1, 2, NULL, NULL, NULL);

-- 应用综合查询 > ks开始 > 身份证号 (business_id=4)
INSERT INTO business VALUES (4, 'app_query', '应用综合查询', '', 'ks', '开始', '', 'idcard', '身份证号', '', 1745366400, 1745366400, 0, 1, 3, NULL, NULL, NULL);

-- 应用综合查询 > ks开始 > 姓名 (business_id=5)
INSERT INTO business VALUES (5, 'app_query', '应用综合查询', '', 'ks', '开始', '', 'name', '姓名', '', 1745366400, 1745366400, 0, 1, 3, NULL, NULL, NULL);

-- 应用综合查询 > jrtt肌肉痛他 > 手机号 (business_id=7)
INSERT INTO business VALUES (7, 'app_query', '应用综合查询', '', 'jrtt', '肌肉痛他', '', 'mobile', '手机号', '', 1745366400, 1745366400, 0, 1, 4, NULL, NULL, NULL);

-- 批量查询 > dy_batch批量调用 (business_id=14)
INSERT INTO business VALUES (14, 'batch_query', '批量查询', '', 'dy_batch', '批量调用', 'dy批量调用', '', '', '', 1745366400, 1745366400, 0, 2, 1, NULL, NULL, NULL);
```

### 7.5 资源业务关联数据

```sql
-- interface1 关联 business_id=1 (dy>手机号)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface1', 1, 1745366400, 1745366400);

-- interface1 关联 business_id=9 (dy>用户id)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface1', 9, 1745366400, 1745366400);

-- interface1 关联 business_id=10 (dy>用户账号)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface1', 10, 1745366400, 1745366400);

-- interface2 关联 business_id=1 (dy>手机号)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface2', 1, 1745366400, 1745366400);

-- interface2 关联 business_id=8 (dy>关键词)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface2', 8, 1745366400, 1745366400);

-- interface2 关联 business_id=9 (dy>用户id)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface2', 9, 1745366400, 1745366400);

-- interface3 关联 business_id=8 (dy>关键词)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface3', 8, 1745366400, 1745366400);

-- interface3 关联 business_id=10 (dy>用户账号)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface3', 10, 1745366400, 1745366400);

-- interface3 关联 business_id=11 (dy>qun号)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface3', 11, 1745366400, 1745366400);

-- interface4 关联 business_id=1 (dy>手机号)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface4', 1, 1745366400, 1745366400);

-- interface4 关联 business_id=8 (dy>关键词)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface4', 8, 1745366400, 1745366400);

-- interface4 关联 business_id=10 (dy>用户账号)
INSERT INTO resource_business (resource_code, business_id, create_time, update_time) VALUES ('interface4', 10, 1745366400, 1745366400);
```

### 7.6 资源字段元数据

```sql
-- interface1 字段元数据（手机号实名认证）
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface1', 'name', '姓名', '姓名', 'varchar', NULL, NULL, 1, 1, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface1', 'mobile', '手机号', '手机号', 'varchar', NULL, NULL, 1, 2, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface1', 'idcard', '身份证号', '身份证号', 'varchar', NULL, NULL, 1, 3, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface1', 'address', '地址', '地址', 'text', NULL, NULL, 1, 4, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface1', 'cert_time', '认证时间', '认证时间', 'bigint', 'yyyy-MM-dd HH:mm:ss', 'timestamp_to_datetime', 1, 5, 'admin', 1745366400);

-- interface2 字段元数据（手机号轨迹查询）
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface2', 'mobile', '手机号', '手机号', 'varchar', NULL, NULL, 1, 1, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface2', 'latitude', '纬度', '纬度', 'varchar', NULL, NULL, 1, 2, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface2', 'longitude', '经度', '经度', 'varchar', NULL, NULL, 1, 3, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface2', 'location_time', '定位时间', '定位时间', 'bigint', 'yyyy-MM-dd HH:mm:ss', 'timestamp_to_datetime', 1, 4, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface2', 'location_type', '定位类型', '定位类型', 'varchar', NULL, NULL, 1, 5, 'admin', 1745366400);

-- interface3 字段元数据（身份证综合查询）
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface3', 'idcard', '身份证号', '身份证号', 'varchar', NULL, NULL, 1, 1, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface3', 'name', '姓名', '姓名', 'varchar', NULL, NULL, 1, 2, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface3', 'gender', '性别', '性别', 'varchar', NULL, NULL, 1, 3, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface3', 'birthday', '出生日期', '出生日期', 'bigint', 'yyyy-MM-dd', 'timestamp_to_date', 1, 4, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface3', 'address', '户籍地址', '户籍地址', 'text', NULL, NULL, 1, 5, 'admin', 1745366400);

-- interface4 字段元数据（关键词搜索）
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface4', 'keyword', '关键词', '关键词', 'varchar', NULL, NULL, 1, 1, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface4', 'match_type', '匹配类型', '匹配类型', 'varchar', NULL, NULL, 1, 2, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface4', 'match_value', '匹配值', '匹配值', 'varchar', NULL, NULL, 1, 3, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface4', 'source', '来源', '来源', 'varchar', NULL, NULL, 1, 4, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface4', 'match_time', '匹配时间', '匹配时间', 'bigint', 'yyyy-MM-dd HH:mm:ss', 'timestamp_to_datetime', 1, 5, 'admin', 1745366400);

-- interface5 字段元数据（MAC地址查询）
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface5', 'mac', 'MAC地址', 'MAC地址', 'varchar', NULL, NULL, 1, 1, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface5', 'device_name', '设备名称', '设备名称', 'varchar', NULL, NULL, 1, 2, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface5', 'ip', 'IP地址', 'IP地址', 'varchar', NULL, NULL, 1, 3, 'admin', 1745366400);
INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, field_type, field_format, field_format_function, is_display, display_order, create_user, create_time)
VALUES ('interface5', 'last_seen_time', '最后发现时间', '最后发现时间', 'bigint', 'yyyy-MM-dd HH:mm:ss', 'timestamp_to_datetime', 1, 4, 'admin', 1745366400);
```

### 7.6 任务测试数据

```sql
-- 任务1：手机号查询（completed状态）
INSERT INTO task (task_id, app_type, task_name, query_type, query_value, status, total_result_count, start_time, end_time, remark, create_user, create_time)
VALUES (1, 'app1', '手机号查询_13800138000_1745366400', 'mobile', '13800138000', 'completed', 3, 1745366400, 1745366420, '正常完成', 'admin', 1745366400);

-- 任务2：身份证查询（running状态）
INSERT INTO task (task_id, app_type, task_name, query_type, query_value, status, total_result_count, start_time, end_time, remark, create_user, create_time)
VALUES (2, 'app1', '身份证查询_110101199001011234_1745366500', 'idcard', '110101199001011234', 'running', 1, 1745366500, NULL, '执行中', 'admin', 1745366500);

-- 任务3：关键词查询（pending状态）
INSERT INTO task (task_id, app_type, task_name, query_type, query_value, status, total_result_count, start_time, end_time, remark, create_user, create_time)
VALUES (3, 'app2', '关键词查询_测试关键词_1745366600', 'keyword', '测试关键词', 'pending', 0, NULL, NULL, '待执行', 'admin', 1745366600);

-- 任务4：手机号查询（failed状态）
INSERT INTO task (task_id, app_type, task_name, query_type, query_value, status, total_result_count, start_time, end_time, remark, create_user, create_time)
VALUES (4, 'app1', '手机号查询_13900139000_1745366700', 'mobile', '13900139000', 'failed', 0, 1745366700, 1745366710, '接口超时', 'admin', 1745366700);

-- 任务5：多资源查询（stopped状态）
INSERT INTO task (task_id, app_type, task_name, query_type, query_value, status, total_result_count, start_time, end_time, remark, create_user, create_time)
VALUES (5, 'app1', '手机号查询_13700137000_1745366800', 'mobile', '13700137000', 'stopped', 1, 1745366800, 1745366815, '手动停止', 'admin', 1745366800);
```

### 7.7 任务参数测试数据

```sql
-- 任务1参数（手机号查询，2个资源）
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, create_time) VALUES (1, 'interface1', 'Q20260423001', 'mobile', '13800138000', 1745366400);
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, create_time) VALUES (1, 'interface2', 'Q20260423001', 'mobile', '13800138000', 1745366400);

-- 任务2参数（身份证查询，2个资源）
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, create_time) VALUES (2, 'interface3', 'Q20260423002', 'idcard', '110101199001011234', 1745366500);
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, create_time) VALUES (2, 'interface4', 'Q20260423002', 'idcard', '110101199001011234', 1745366500);

-- 任务3参数（关键词查询，1个资源）
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, create_time) VALUES (3, 'interface4', 'Q20260423003', 'keyword', '测试关键词', 1745366600);

-- 任务4参数（手机号查询，1个资源）
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, create_time) VALUES (4, 'interface1', 'Q20260423004', 'mobile', '13900139000', 1745366700);

-- 任务5参数（手机号查询，3个资源）
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, create_time) VALUES (5, 'interface1', 'Q20260423005', 'mobile', '13700137000', 1745366800);
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, create_time) VALUES (5, 'interface2', 'Q20260423005', 'mobile', '13700137000', 1745366800);
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, create_time) VALUES (5, 'interface4', 'Q20260423005', 'mobile', '13700137000', 1745366800);
```

### 7.8 任务指令测试数据

```sql
-- 任务1指令
INSERT INTO task_command (op_id, task_id, query_id, resource_code, request_param, status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, create_user, create_time)
VALUES (2026999, 1, 1, 'interface1', '{"sein":"13800138000"}', 'success', 2, 1745366401, 1745366402, 1745366415, NULL, NULL, 'admin', 1745366401);
INSERT INTO task_command (op_id, task_id, query_id, resource_code, request_param, status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, create_user, create_time)
VALUES (2027000, 1, 1, 'interface2', '{"phone":"13800138000"}', 'success', 1, 1745366401, 1745366403, 1745366418, NULL, NULL, 'admin', 1745366401);

-- 任务2指令
INSERT INTO task_command (op_id, task_id, query_id, resource_code, request_param, status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, create_user, create_time)
VALUES (2027001, 2, 2, 'interface3', '{"sfzh":"110101199001011234"}', 'success', 1, 1745366501, 1745366502, 1745366510, NULL, NULL, 'admin', 1745366501);
INSERT INTO task_command (op_id, task_id, query_id, resource_code, request_param, status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, create_user, create_time)
VALUES (2027002, 2, 2, 'interface4', '{"sfzh":"110101199001011234"}', 'running', 0, 1745366501, 1745366503, NULL, NULL, NULL, 'admin', 1745366501);

-- 任务3指令
INSERT INTO task_command (op_id, task_id, query_id, resource_code, request_param, status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, create_user, create_time)
VALUES (2027003, 3, 3, 'interface4', '{"kw":"测试关键词"}', 'pending', 0, NULL, NULL, NULL, NULL, NULL, 'admin', 1745366600);

-- 任务4指令
INSERT INTO task_command (op_id, task_id, query_id, resource_code, request_param, status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, create_user, create_time)
VALUES (2027004, 4, 4, 'interface1', '{"sein":"13900139000"}', 'failed', 0, 1745366701, 1745366702, 1745366710, '连接超时: Connection timed out', NULL, 'admin', 1745366701);

-- 任务5指令
INSERT INTO task_command (op_id, task_id, query_id, resource_code, request_param, status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, create_user, create_time)
VALUES (2027005, 5, 5, 'interface1', '{"sein":"13700137000"}', 'success', 1, 1745366801, 1745366802, 1745366808, NULL, NULL, 'admin', 1745366801);
INSERT INTO task_command (op_id, task_id, query_id, resource_code, request_param, status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, create_user, create_time)
VALUES (2027006, 5, 5, 'interface2', '{"phone":"13700137000"}', 'stopped', 0, 1745366801, 1745366803, NULL, '手动停止任务', NULL, 'admin', 1745366801);
INSERT INTO task_command (op_id, task_id, query_id, resource_code, request_param, status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, create_user, create_time)
VALUES (2027007, 5, 5, 'interface4', '{"sein":"13700137000"}', 'stopped', 0, 1745366801, NULL, NULL, '手动停止任务', NULL, 'admin', 1745366801);
```

### 7.9 结果表测试数据

```sql
-- 创建interface1结果表
CREATE SEQUENCE IF NOT EXISTS result_interface1_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;

DROP TABLE IF EXISTS result_interface1;
CREATE TABLE result_interface1 (
  id INT PRIMARY KEY DEFAULT nextval('result_interface1_id_seq'::regclass),
  task_id INT NOT NULL,
  op_id INT NOT NULL,
  resource_code VARCHAR(50) NOT NULL,
  name VARCHAR(255),
  mobile VARCHAR(50),
  idcard VARCHAR(50),
  address TEXT,
  cert_time BIGINT,
  create_time BIGINT NOT NULL
);

CREATE INDEX idx_result_interface1_task_id ON result_interface1(task_id);
CREATE INDEX idx_result_interface1_op_id ON result_interface1(op_id);

COMMENT ON TABLE result_interface1 IS '结果表-手机号实名认证';
COMMENT ON COLUMN result_interface1.id IS '结果ID';
COMMENT ON COLUMN result_interface1.task_id IS '任务ID';
COMMENT ON COLUMN result_interface1.op_id IS '指令ID';
COMMENT ON COLUMN result_interface1.resource_code IS '资源编码';
COMMENT ON COLUMN result_interface1.name IS '姓名';
COMMENT ON COLUMN result_interface1.mobile IS '手机号';
COMMENT ON COLUMN result_interface1.idcard IS '身份证号';
COMMENT ON COLUMN result_interface1.address IS '地址';
COMMENT ON COLUMN result_interface1.cert_time IS '认证时间';
COMMENT ON COLUMN result_interface1.create_time IS '创建时间';

-- interface1结果数据
INSERT INTO result_interface1 (task_id, op_id, resource_code, name, mobile, idcard, address, cert_time, create_time) VALUES (1, 2026999, 'interface1', '张三', '13800138000', '110101199001011234', '北京市东城区XX路XX号', 1745366400, 1745366415);
INSERT INTO result_interface1 (task_id, op_id, resource_code, name, mobile, idcard, address, cert_time, create_time) VALUES (1, 2026999, 'interface1', '张三', '13800138000', '110101199001011234', '北京市朝阳区YY路YY号', 1745300000, 1745366415);
INSERT INTO result_interface1 (task_id, op_id, resource_code, name, mobile, idcard, address, cert_time, create_time) VALUES (5, 2027005, 'interface1', '王五', '13700137000', '320102198805052345', '上海市黄浦区ZZ路ZZ号', 1745200000, 1745366808);

-- 创建interface2结果表
CREATE SEQUENCE IF NOT EXISTS result_interface2_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;

DROP TABLE IF EXISTS result_interface2;
CREATE TABLE result_interface2 (
  id INT PRIMARY KEY DEFAULT nextval('result_interface2_id_seq'::regclass),
  task_id INT NOT NULL,
  op_id INT NOT NULL,
  resource_code VARCHAR(50) NOT NULL,
  mobile VARCHAR(50),
  latitude VARCHAR(50),
  longitude VARCHAR(50),
  location_time BIGINT,
  location_type VARCHAR(50),
  create_time BIGINT NOT NULL
);

CREATE INDEX idx_result_interface2_task_id ON result_interface2(task_id);
CREATE INDEX idx_result_interface2_op_id ON result_interface2(op_id);

COMMENT ON TABLE result_interface2 IS '结果表-手机号轨迹查询';

-- interface2结果数据
INSERT INTO result_interface2 (task_id, op_id, resource_code, mobile, latitude, longitude, location_time, location_type, create_time) VALUES (1, 2027000, 'interface2', '13800138000', '39.9042', '116.4074', 1745366000, '基站定位', 1745366418);

-- 创建interface3结果表
CREATE SEQUENCE IF NOT EXISTS result_interface3_id_seq INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1;

DROP TABLE IF EXISTS result_interface3;
CREATE TABLE result_interface3 (
  id INT PRIMARY KEY DEFAULT nextval('result_interface3_id_seq'::regclass),
  task_id INT NOT NULL,
  op_id INT NOT NULL,
  resource_code VARCHAR(50) NOT NULL,
  idcard VARCHAR(50),
  name VARCHAR(255),
  gender VARCHAR(10),
  birthday BIGINT,
  address TEXT,
  create_time BIGINT NOT NULL
);

CREATE INDEX idx_result_interface3_task_id ON result_interface3(task_id);
CREATE INDEX idx_result_interface3_op_id ON result_interface3(op_id);

COMMENT ON TABLE result_interface3 IS '结果表-身份证综合查询';

-- interface3结果数据
INSERT INTO result_interface3 (task_id, op_id, resource_code, idcard, name, gender, birthday, address, create_time) VALUES (2, 2027001, 'interface3', '110101199001011234', '李四', '男', 631152000, '北京市东城区XX街道XX社区', 1745366510);
```

## 7. 接口设计

### 7.1 首页接口

#### 7.1.1 获取业务分类树（第一层）
```
GET /api/business/firstLevel
```

**功能说明**: 获取首页第一层业务分类（按business_first去重），用于首页展示应用入口

**请求参数**: 无

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "businessFirst": "app_query",
      "businessFirstName": "应用综合查询",
      "businessFirstImage": null,
      "businessFirstSort": 1
    },
    {
      "businessFirst": "batch_query",
      "businessFirstName": "批量查询",
      "businessFirstImage": null,
      "businessFirstSort": 2
    }
  ]
}
```

**查询逻辑**:
1. 查询business表，按business_first分组去重
2. 按business_first_sort排序
3. 返回business_first、business_first_name、business_first_image字段
4. 图片为空时前端显示默认图标

**SQL**:
```sql
SELECT DISTINCT business_first, business_first_name, business_first_image, business_first_sort
FROM business
WHERE delete_flag = 0
ORDER BY business_first_sort;
```

#### 7.1.2 获取业务分类树（第二层）
```
GET /api/business/secondLevel?businessFirst={businessFirst}
```

**功能说明**: 根据第一层业务编码，获取第二层业务分类（按business_second去重）

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| businessFirst | String | 是 | 业务一级编码 |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "businessSecond": "dy",
      "businessSecondName": "调用",
      "businessSecondDescription": "",
      "businessSecondImage": null,
      "businessSecondSort": 1
    },
    {
      "businessSecond": "wb",
      "businessSecondName": "旺步",
      "businessSecondDescription": "",
      "businessSecondImage": null,
      "businessSecondSort": 2
    },
    {
      "businessSecond": "ks",
      "businessSecondName": "开始",
      "businessSecondDescription": "",
      "businessSecondImage": null,
      "businessSecondSort": 3
    }
  ]
}
```

**SQL**:
```sql
SELECT DISTINCT business_second, business_second_name, business_second_description, 
       business_second_image, business_second_sort
FROM business
WHERE business_first = ? AND delete_flag = 0
ORDER BY business_second_sort;
```

---

### 7.2 搜索页接口

#### 7.2.1 获取查询类型下拉列表
```
GET /api/business/thirdList?businessFirst={businessFirst}&businessSecond={businessSecond}
```

**功能说明**: 根据一级和二级业务编码，获取三级业务列表（用于搜索页下拉框）

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| businessFirst | String | 是 | 业务一级编码 |
| businessSecond | String | 是 | 业务二级编码 |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "businessId": 1,
      "businessThird": "mobile",
      "businessThirdName": "手机号",
      "businessThirdSort": 1
    },
    {
      "businessId": 8,
      "businessThird": "keyword",
      "businessThirdName": "关键词",
      "businessThirdSort": 2
    },
    {
      "businessId": 9,
      "businessThird": "acid",
      "businessThirdName": "用户id",
      "businessThirdSort": 3
    }
  ]
}
```

**SQL**:
```sql
SELECT business_id, business_third, business_third_name, business_third_sort
FROM business
WHERE business_first = ? 
  AND business_second = ? 
  AND delete_flag = 0
ORDER BY business_third_sort;
```

#### 7.2.2 根据业务ID获取可用资源列表
```
GET /api/resource/listByBusinessId?businessId={businessId}
```

**功能说明**: 用户选择三级业务后，根据business_id获取该业务下可用的资源列表

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| businessId | Integer | 是 | 业务ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "resourceCode": "interface1",
      "resourceName": "信息查询1",
      "apiRemark": "根据信息查询1",
      "sortOrder": 1
    },
    {
      "resourceCode": "interface2",
      "resourceName": "信息查询2",
      "apiRemark": "根据信息查询2",
      "sortOrder": 2
    }
  ]
}
```

**查询逻辑**:
1. 根据business_id查询resource_business表，获取resource_code列表
2. 关联resource表获取资源详细信息
3. 过滤status=1（启用状态）的资源

**SQL**:
```sql
SELECT r.resource_code, r.resource_name, r.api_remark, r.sort_order
FROM resource r
INNER JOIN resource_business rb ON r.resource_code = rb.resource_code
WHERE rb.business_id = ?
  AND r.status = 1
  AND r.delete_flag = 0
  AND rb.delete_flag = 0
ORDER BY r.sort_order;
```

#### 7.2.2 创建查询任务
```
POST /api/task/create
```

**功能说明**: 用户提交查询，创建任务

**请求参数**:
```json
{
  "businessFirst": "app_query",
  "businessSecond": "dy",
  "businessThird": "mobile",
  "queryValue": "13800138000",
  "resourceCodes": ["interface1", "interface2"],
  "createUser": "admin",
  "xspUser": {
    "appname": "测试应用",
    "iscase": "true",
    "appid": "APP001",
    "deptcode": "DEPT001",
    "cert": "110101199001011234",
    "caseno": "CASE1777280226504",
    "areacode": "AREA001",
    "realname": "测试用户",
    "deptname": "测试部门"
  },
  "timeType": "24h",
  "startTime": "2026-04-20 00:00:00",
  "endTime": "2026-04-27 00:00:00"
}
```

| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| businessFirst | String | 否 | 业务一级编码 |
| businessSecond | String | 是 | 业务二级编码（作为app_type） |
| businessThird | String | 是 | 业务三级编码（作为query_type） |
| queryValue | String | 是 | 查询值 |
| resourceCodes | Array | 是 | 选择的资源编码列表 |
| createUser | String | 是 | 创建用户 |
| xspUser | Object | 否 | 用户信息JSON对象 |
| timeType | String | 否 | 时间类型（24h/48h/week/month/3month/6month/year/custom） |
| startTime | String | 否 | 自定义开始时间（格式：yyyy-MM-dd HH:mm:ss） |
| endTime | String | 否 | 自定义结束时间（格式：yyyy-MM-dd HH:mm:ss） |

**xspUser对象说明**:
| 字段名 | 类型 | 说明 |
| --- | --- | --- |
| appname | String | 应用名称 |
| iscase | String | 是否案件（true/false） |
| appid | String | 应用ID |
| deptcode | String | 部门编码 |
| cert | String | 证件号 |
| caseno | String | 案件编号 |
| areacode | String | 区域编码 |
| realname | String | 真实姓名 |
| deptname | String | 部门名称 |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "taskId": 123,
    "taskName": "手机号查询_13800138000_1745366400"
  }
}
```

**处理逻辑**:
1. 生成task_name: `{businessThirdName}查询_{queryValue}_{timestamp}`
2. 设置app_type为businessSecond（如：dy）
3. 设置query_type为businessThird（如：mobile）
4. 计算时间范围（根据timeType或自定义时间）
5. 插入task表，状态为pending，xsp_user序列化为JSON字符串存储
6. 生成query_id（唯一标识，自增序号，如：1, 2, 3...）
7. 为每个resourceCode插入task_param记录，设置query_id和时间范围
8. 为每个resourceCode插入task_command记录，状态为pending，设置query_id
9. 返回taskId

**SQL**:
```sql
-- 1. 插入任务表
INSERT INTO task (app_type, task_name, query_type, query_value, status, xsp_user, create_user, create_time)
VALUES (?, ?, ?, ?, 'pending', ?::json, ?, ?);

-- 2. 插入任务参数表（每个资源一条），返回param_id
INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, start_time, end_time, create_time)
VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING param_id;

-- 3. 插入任务指令表（每个资源一条），设置query_id和param_id
INSERT INTO task_command (task_id, query_id, resource_code, status, param_id, create_user, create_time)
VALUES (?, ?, ?, 'pending', ?, ?, ?);
```

---

### 7.3 任务页接口

#### 7.3.1 获取任务列表
```
GET /api/task/list?pageNo=1&pageItems=10&status=&startTime=&endTime=&queryType=
```

**功能说明**: 分页查询任务列表

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| pageNo | Integer | 否 | 页码，默认1 |
| pageItems | Integer | 否 | 每页条数，默认10 |
| status | String | 否 | 任务状态筛选 |
| startTime | Long | 否 | 创建时间起始（时间戳） |
| endTime | Long | 否 | 创建时间结束（时间戳） |
| queryType | String | 否 | 查询类型筛选 |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 100,
    "pageNo": 1,
    "pageItems": 10,
    "list": [
      {
        "taskId": 1,
        "taskName": "手机号查询_13800138000_1745366400",
        "queryType": "mobile",
        "queryValue": "13800138000",
        "status": "completed",
        "statusName": "执行完成",
        "totalResultCount": 3,
        "startTime": 1745366400,
        "endTime": 1745366420,
        "createTime": 1745366400,
        "createUser": "admin"
      }
    ]
  }
}
```

**查询逻辑**:
1. 根据条件查询task表
2. 关联dictionary表获取状态名称
3. 分页返回

**SQL**:
```sql
SELECT t.task_id, t.task_name, t.query_type, t.query_value, t.status,
       t.total_result_count, t.start_time, t.end_time, t.create_time, t.create_user,
       d.name as status_name
FROM task t
LEFT JOIN dictionary d ON d.type = 'task_status' AND d.code = t.status
WHERE t.delete_flag = 0
  AND (? IS NULL OR t.status = ?)
  AND (? IS NULL OR t.create_time >= ?)
  AND (? IS NULL OR t.create_time <= ?)
  AND (? IS NULL OR t.query_type = ?)
ORDER BY t.create_time DESC
LIMIT ? OFFSET ?;
```

#### 7.3.2 获取任务详情
```
GET /api/task/detail?taskId={taskId}
```

**功能说明**: 获取任务详情，包含任务基本信息和指令执行情况

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| taskId | Integer | 是 | 任务ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "task": {
      "taskId": 1,
      "taskName": "手机号查询_13800138000_1745366400",
      "queryType": "mobile",
      "queryValue": "13800138000",
      "status": "completed",
      "statusName": "执行完成",
      "totalResultCount": 3,
      "startTime": 1745366400,
      "endTime": 1745366420
    },
    "commands": [
      {
        "opId": 2026999,
        "resourceCode": "interface1",
        "resourceName": "信息查询1",
        "status": "success",
        "statusName": "成功",
        "resultCount": 2,
        "startTime": 1745366402,
        "completeTime": 1745366415,
        "errorMsg": null
      },
      {
        "opId": 2027000,
        "resourceCode": "interface2",
        "resourceName": "信息查询2",
        "status": "success",
        "statusName": "成功",
        "resultCount": 1,
        "startTime": 1745366403,
        "completeTime": 1745366418,
        "errorMsg": null
      }
    ]
  }
}
```

**SQL**:
```sql
-- 1. 查询任务信息
SELECT t.*, d.name as status_name
FROM task t
LEFT JOIN dictionary d ON d.type = 'task_status' AND d.code = t.status
WHERE t.task_id = ? AND t.delete_flag = 0;

-- 2. 查询指令信息
SELECT tc.op_id, tc.resource_code, tc.status, tc.result_count,
       tc.start_time, tc.complete_time, tc.error_msg,
       r.resource_name, d.name as status_name
FROM task_command tc
LEFT JOIN resource r ON tc.resource_code = r.resource_code
LEFT JOIN dictionary d ON d.type = 'command_status' AND d.code = tc.status
WHERE tc.task_id = ? AND tc.delete_flag = 0
ORDER BY tc.op_id;
```

#### 7.3.3 停止任务
```
POST /api/task/stop
```

**功能说明**: 停止正在执行的任务（界面需设计暂停图标）

**请求参数**:
```json
{
  "taskId": 123
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**处理逻辑**:
1. 更新task表状态为stopped
2. 更新所有pending/running状态的task_command为stopped

**SQL**:
```sql
-- 1. 更新任务状态
UPDATE task SET status = 'stopped', end_time = ?, update_time = ?
WHERE task_id = ?;

-- 2. 更新指令状态
UPDATE task_command 
SET status = 'stopped', error_msg = '手动停止任务', update_time = ?
WHERE task_id = ? AND status IN ('pending', 'running');
```

#### 7.3.4 删除任务
```
POST /api/task/delete
```

**功能说明**: 逻辑删除任务（界面需设计删除图标）

**请求参数**:
```json
{
  "taskId": 123
}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": null
}
```

**处理逻辑**:
1. 逻辑删除task表记录（delete_flag=1）
2. 逻辑删除关联的task_command记录

**SQL**:
```sql
-- 1. 逻辑删除任务
UPDATE task SET delete_flag = 1, update_time = ?
WHERE task_id = ?;

-- 2. 逻辑删除指令
UPDATE task_command SET delete_flag = 1, update_time = ?
WHERE task_id = ?;
```

---

### 7.4 结果页接口

#### 7.4.1 获取任务结果概览
```
GET /api/result/overview?taskId={taskId}
```

**功能说明**: 获取任务结果概览，包含每个资源的查询结果统计

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| taskId | Integer | 是 | 任务ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "taskId": 1,
    "taskName": "手机号查询_13800138000_1745366400",
    "status": "completed",
    "totalResultCount": 3,
    "resources": [
      {
        "resourceCode": "interface1",
        "resourceName": "手机号实名认证",
        "opId": 2026999,
        "status": "success",
        "resultCount": 2,
        "hasData": true
      },
      {
        "resourceCode": "interface2",
        "resourceName": "手机号轨迹查询",
        "opId": 2027000,
        "status": "success",
        "resultCount": 1,
        "hasData": true
      }
    ]
  }
}
```

**SQL**:
```sql
-- 查询任务及指令概览
SELECT t.task_id, t.task_name, t.status, t.total_result_count,
       tc.op_id, tc.resource_code, tc.status as cmd_status, tc.result_count,
       r.resource_name
FROM task t
LEFT JOIN task_command tc ON t.task_id = tc.task_id AND tc.delete_flag = 0
LEFT JOIN resource r ON tc.resource_code = r.resource_code
WHERE t.task_id = ? AND t.delete_flag = 0;
```

#### 7.4.2 获取资源结果数据（分页）
```
GET /api/result/data?taskId={taskId}&resourceCode={resourceCode}&pageNo=1&pageItems=10
```

**功能说明**: 获取指定资源的结果数据，支持分页。根据资源配置中的 `result_table` 字段确定查询的目标表。

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| taskId | Integer | 是 | 任务ID |
| resourceCode | String | 是 | 资源编码 |
| pageNo | Integer | 否 | 页码，默认1 |
| pageItems | Integer | 否 | 每页条数，默认10 |

**处理逻辑**:
1. 根据 `taskId` 和 `resourceCode` 查询 `resource` 表，获取 `result_table` 字段
2. 根据 `result_table` 字段值查询对应的结果表（如：test3、test4、test5等）
3. 从 `resource_field_metadata` 表获取字段配置（`is_display=1` 的字段）
4. 应用字段格式化函数（`field_format_function`）对数据进行转换
5. 返回转换后的数据

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "resourceCode": "interface1",
    "resourceName": "手机号实名认证",
    "resultCount": 2,
    "fields": [
      {
        "fieldNameEn": "name",
        "fieldNameCn": "姓名",
        "showFieldName": "姓名",
        "fieldType": "varchar",
        "fieldFormat": null,
        "fieldFormatFunction": null,
        "displayOrder": 1
      },
      {
        "fieldNameEn": "mobile",
        "fieldNameCn": "手机号",
        "showFieldName": "手机号",
        "fieldType": "varchar",
        "displayOrder": 2
      },
      {
        "fieldNameEn": "cert_time",
        "fieldNameCn": "认证时间",
        "showFieldName": "认证时间",
        "fieldType": "bigint",
        "fieldFormat": "yyyy-MM-dd HH:mm:ss",
        "fieldFormatFunction": "timestamp_to_datetime",
        "displayOrder": 5
      }
    ],
    "total": 2,
    "pageNo": 1,
    "pageItems": 10,
    "list": [
      {
        "name": "张三",
        "mobile": "13800138000",
        "idcard": "110101199001011234",
        "address": "北京市东城区XX路XX号",
        "cert_time": 1745366400
      }
    ]
  }
}
```

**查询逻辑**:
1. 查询resource表获取result_table字段
2. 查询resource_field_metadata表获取字段元数据（is_display=1的字段）
3. 动态查询结果表（如：test3、test4、test5等，由resource.result_table指定）
4. 根据fieldFormatFunction对字段值进行格式化

**SQL**:
```sql
-- 1. 查询资源配置，获取结果表名
SELECT result_table FROM resource WHERE resource_code = ? AND delete_flag = 0;

-- 2. 查询字段元数据
SELECT field_name_en, field_name_cn, show_field_name, field_type,
       field_format, field_format_function, display_order
FROM resource_field_metadata
WHERE resource_code = ?
  AND is_display = 1
  AND delete_flag = 0
ORDER BY display_order;

-- 3. 动态查询结果表（示例：test3）
SELECT address, updatetime, remark, source, querytype, score, field1, phone, 
       createtime, idcard, name, queryvalue, field3, field2, field5, status, interfacenum, field4
FROM test3
WHERE task_id = ?
ORDER BY create_time DESC
LIMIT ? OFFSET ?;
```

#### 7.4.3 导出结果数据
```
GET /api/result/export?taskId={taskId}&resourceCode={resourceCode}
```

**功能说明**: 导出指定资源的结果数据为Excel

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| taskId | Integer | 是 | 任务ID |
| resourceCode | String | 是 | 资源编码 |

**响应**: Excel文件流

---

### 7.5 字典接口

#### 7.5.1 获取字典列表
```
GET /api/dictionary/list?type={type}
```

**功能说明**: 根据字典类型获取字典列表

**请求参数**:
| 参数名 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| type | String | 是 | 字典类型（task_status、command_status、query_type等） |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {"code": "pending", "name": "待执行", "sortOrder": 1},
    {"code": "running", "name": "执行中", "sortOrder": 2},
    {"code": "completed", "name": "执行完成", "sortOrder": 3},
    {"code": "failed", "name": "执行失败", "sortOrder": 4},
    {"code": "stopped", "name": "已停止", "sortOrder": 5}
  ]
}
```

**SQL**:
```sql
SELECT code, name, sort_order
FROM dictionary
WHERE type = ? AND delete_flag = 0
ORDER BY sort_order;
```

---

### 7.6 资源管理接口（后台管理）
需要设计一个html页面，注意要遵循fh-ui规范
#### 7.6.1 获取资源详情
```
GET /api/resource/detail?resourceCode={resourceCode}
```

#### 7.6.2 新增资源
```
POST /api/resource/add
```

#### 7.6.3 更新资源
```
POST /api/resource/update
```

#### 7.6.4 删除资源
```
POST /api/resource/delete
```

#### 7.6.5 获取资源参数映射
```
GET /api/resource/paramList?resourceCode={resourceCode}
```

#### 7.6.6 获取资源业务关联
```
GET /api/resource/businessList?resourceCode={resourceCode}
```

---

### 7.7 元数据管理接口（后台管理）

#### 7.7.1 获取字段元数据列表
```
GET /api/metadata/list?resourceCode={resourceCode}
```

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "resourceCode": "interface1",
      "fieldNameEn": "name",
      "fieldNameCn": "姓名",
      "showFieldName": "姓名",
      "fieldType": "varchar",
      "fieldFormat": null,
      "fieldFormatFunction": null,
      "isDisplay": 1,
      "displayOrder": 1
    }
  ]
}
```

**SQL**:
```sql
SELECT id, resource_code, field_name_en, field_name_cn, show_field_name,
       field_type, field_format, field_format_function, is_display, display_order
FROM resource_field_metadata
WHERE resource_code = ? AND delete_flag = 0
ORDER BY display_order;
```

#### 7.7.2 更新字段元数据
```
POST /api/metadata/update
```

**请求参数**:
```json
{
  "id": 1,
  "showFieldName": "姓名",
  "isDisplay": 1,
  "displayOrder": 1,
  "fieldFormat": null,
  "fieldFormatFunction": null
}
```

**SQL**:
```sql
UPDATE resource_field_metadata
SET show_field_name = ?, is_display = ?, display_order = ?,
    field_format = ?, field_format_function = ?, update_time = ?
WHERE id = ?;
```

## 8. 定时任务

### 8.1 任务轮询
- 间隔：5秒
- 功能：轮询待处理任务，放入队列执行

### 8.2 元数据更新
- 间隔：每月1号凌晨
- 功能：爬取所有资源接口，更新字段元数据

### 8.3 Token刷新
- 间隔：根据Token有效期配置
- 功能：刷新各资源的Token

## 9. 异常处理

### 9.1 接口调用失败
- 记录错误信息到 task_command.error_msg
- 更新指令状态为 failed
- 支持手动重试

### 9.2 动态建表失败
- 记录日志
- 使用默认表结构
- 通知管理员

### 9.3 数据解析失败
- 记录原始数据
- 跳过错误数据
- 继续处理其他数据

## 10. 性能优化

### 10.1 数据库优化
- 结果表按 task_id 分区
- 定期归档历史数据
- 建立必要索引

### 10.2 并发处理
- 使用线程池处理任务
- 队列控制并发数
- 资源级别的限流

### 10.3 缓存优化
- Token缓存
- 资源配置缓存
- 元数据缓存

## 11. 安全设计

### 11.1 接口安全
- Token认证
- 请求签名
- HTTPS传输

### 11.2 数据安全
- 敏感字段加密存储
- 访问日志记录
- 权限控制

## 12. 后台管理模块

### 12.1 功能概述
后台管理模块提供系统配置和数据管理的统一入口，包括：
- 业务分类管理：管理首页展示的业务分类（一级、二级、三级）
- 资源管理：管理查询资源，包括接口配置、状态控制
- 资源参数映射：管理前端参数与第三方接口参数的映射关系
- 资源业务关联：管理资源与业务分类的关联关系
- 元数据管理：管理结果字段的中英文映射、展示配置
- 字典管理：管理系统中各类字典数据
- 任务管理：查看和管理查询任务

### 12.2 管理页面设计

#### 12.2.1 页面布局
```
后台管理页面 (admin.html)
├── 顶部导航栏
│   ├── 系统标题
│   └── 返回首页链接
├── 左侧菜单栏
│   ├── 业务分类管理
│   ├── 资源管理
│   │   ├── 资源列表
│   │   ├── 资源参数映射
│   │   └── 资源业务关联
│   ├── 元数据管理
│   ├── 字典管理
│   └── 任务管理
└── 右侧内容区
    └── 各管理模块内容
```

#### 12.2.2 业务分类管理
**功能列表**：
- 查看业务分类树形结构（一级→二级→三级）
- 新增/编辑/删除业务分类
- 控制是否在首页展示（is_display字段）
- 调整排序
- 上传/管理图标

**界面元素**：
- 树形展示组件
- 新增/编辑表单弹窗
- 拖拽排序
- 显示/隐藏开关

#### 12.2.3 资源管理
**功能列表**：
- 资源列表展示（分页）
- 新增/编辑/删除资源
- 启用/禁用资源
- 配置接口URL、请求方法
- 配置Token获取方式

**界面元素**：
- 资源列表表格
- 新增/编辑表单弹窗
- 状态开关
- 测试连接按钮

#### 12.2.4 资源参数映射
**功能列表**：
- 按资源查看参数映射列表
- 新增/编辑/删除映射关系
- 批量导入映射

**界面元素**：
- 资源选择下拉
- 映射关系表格
- 新增/编辑表单

#### 12.2.5 资源业务关联
**功能列表**：
- 按资源查看关联的业务列表
- 按业务查看关联的资源列表
- 新增/删除关联关系
- 批量关联

**界面元素**：
- 双向视图切换（资源视角/业务视角）
- 关联列表
- 批量选择弹窗

#### 12.2.6 元数据管理
**功能列表**：
- 按资源查看字段元数据
- 新增/编辑/删除字段
- 配置字段展示名称、类型
- 配置格式化规则
- 调整展示顺序
- 控制是否展示

**界面元素**：
- 资源选择下拉
- 字段列表表格（支持拖拽排序）
- 新增/编辑表单
- 展示开关

#### 12.2.7 字典管理
**功能列表**：
- 按类型查看字典列表
- 新增/编辑/删除字典项
- 调整排序

**界面元素**：
- 类型选择下拉
- 字典列表表格
- 新增/编辑表单

#### 12.2.8 任务管理
**功能列表**：
- 任务列表展示（分页、筛选）
- 查看任务详情
- 停止/删除任务
- 重试失败任务

**界面元素**：
- 筛选条件（状态、时间范围）
- 任务列表表格
- 详情弹窗

### 12.3 后台管理API设计

#### 12.3.1 业务分类管理API

**获取业务分类树**
```
GET /api/admin/business/tree
```
**响应**:
```json
{
  "code": 200,
  "data": [
    {
      "businessFirst": "app_query",
      "businessFirstName": "应用综合查询",
      "firstSort": 1,
      "firstDisplay": 1,
      "children": [
        {
          "businessSecond": "dy",
          "businessSecondName": "调用",
          "secondSort": 1,
          "children": [
            {
              "businessId": 1,
              "businessThird": "phone",
              "businessThirdName": "手机号",
              "thirdSort": 1
            }
          ]
        }
      ]
    }
  ]
}
```

**新增业务分类**
```
POST /api/admin/business/create
```
**请求参数**:
```json
{
  "businessFirst": "app_query",
  "businessFirstName": "应用综合查询",
  "businessSecond": "dy",
  "businessSecondName": "调用",
  "businessThird": "phone",
  "businessThirdName": "手机号",
  "firstSort": 1,
  "secondSort": 1,
  "thirdSort": 1
}
```

**更新业务分类**
```
POST /api/admin/business/update
```

**删除业务分类**
```
POST /api/admin/business/delete
```
**请求参数**:
```json
{
  "businessId": 1
}
```

**更新显示状态**
```
POST /api/admin/business/updateDisplay
```
**请求参数**:
```json
{
  "businessId": 1,
  "isDisplay": 1
}
```

#### 12.3.2 资源管理API

**获取资源列表**
```
GET /api/admin/resource/list?pageNo=1&pageItems=10&keyword=
```

**新增资源**
```
POST /api/admin/resource/create
```
**请求参数**:
```json
{
  "resourceCode": "interface1",
  "resourceName": "接口1",
  "apiUrl": "http://xxx/api/query",
  "apiMethod": "POST",
  "apiRemark": "查询接口",
  "needToken": 1,
  "tokenUrl": "http://xxx/api/token",
  "status": 1,
  "sortOrder": 1
}
```

**更新资源**
```
POST /api/admin/resource/update
```

**删除资源**
```
POST /api/admin/resource/delete
```
**请求参数**:
```json
{
  "resourceCode": "interface1"
}
```

**更新资源状态**
```
POST /api/admin/resource/updateStatus
```
**请求参数**:
```json
{
  "resourceCode": "interface1",
  "status": 1
}
```

#### 12.3.3 资源参数映射API

**获取参数映射列表**
```
GET /api/admin/resource/paramList?resourceCode=interface1
```

**新增参数映射**
```
POST /api/admin/resource/paramCreate
```
**请求参数**:
```json
{
  "resourceCode": "interface1",
  "queryType": "phone",
  "apiQueryType": "mobile"
}
```

**更新参数映射**
```
POST /api/admin/resource/paramUpdate
```

**删除参数映射**
```
POST /api/admin/resource/paramDelete
```

#### 12.3.4 资源业务关联API

**获取关联列表（按资源）**
```
GET /api/admin/resource/businessList?resourceCode=interface1
```

**获取关联列表（按业务）**
```
GET /api/admin/business/resourceList?businessId=1
```

**新增关联**
```
POST /api/admin/resource/linkBusiness
```
**请求参数**:
```json
{
  "resourceCode": "interface1",
  "businessId": 1
}
```

**批量关联**
```
POST /api/admin/resource/batchLinkBusiness
```
**请求参数**:
```json
{
  "resourceCode": "interface1",
  "businessIds": [1, 2, 3]
}
```

**删除关联**
```
POST /api/admin/resource/unlinkBusiness
```

#### 12.3.5 元数据管理API

**获取字段元数据列表**
```
GET /api/admin/metadata/list?resourceCode=interface1
```

**新增字段元数据**
```
POST /api/admin/metadata/create
```
**请求参数**:
```json
{
  "resourceCode": "interface1",
  "fieldNameEn": "phone",
  "fieldNameCn": "手机号",
  "showFieldName": "手机号",
  "fieldType": "varchar",
  "fieldFormat": null,
  "fieldFormatFunction": null,
  "isDisplay": 1,
  "displayOrder": 1
}
```

**更新字段元数据**
```
POST /api/admin/metadata/update
```

**删除字段元数据**
```
POST /api/admin/metadata/delete
```

**批量更新排序**
```
POST /api/admin/metadata/batchUpdateOrder
```
**请求参数**:
```json
{
  "items": [
    {"id": 1, "displayOrder": 1},
    {"id": 2, "displayOrder": 2}
  ]
}
```

#### 12.3.6 字典管理API

**获取字典列表**
```
GET /api/admin/dictionary/list?type=app_type
```

**新增字典**
```
POST /api/admin/dictionary/create
```
**请求参数**:
```json
{
  "type": "app_type",
  "code": "new_app",
  "name": "新应用",
  "sortOrder": 10
}
```

**更新字典**
```
POST /api/admin/dictionary/update
```

**删除字典**
```
POST /api/admin/dictionary/delete
```

#### 12.3.7 任务管理API（管理端）

**获取任务列表**
```
GET /api/admin/task/list?pageNo=1&pageItems=10&status=&startTime=&endTime=
```

**获取任务详情**
```
GET /api/admin/task/detail?taskId=1
```

**停止任务**
```
POST /api/admin/task/stop
```

**删除任务**
```
POST /api/admin/task/delete
```

**重试任务**
```
POST /api/admin/task/retry
```

### 12.4 数据库扩展

#### 12.4.1 业务表扩展字段
```sql
ALTER TABLE business ADD COLUMN first_is_display INT DEFAULT 1;
ALTER TABLE business ADD COLUMN second_is_display INT DEFAULT 1;
ALTER TABLE business ADD COLUMN third_is_display INT DEFAULT 1;
```

#### 12.4.2 资源表 result_table 字段说明
```sql
-- 资源表result_table字段用于指定存储结果的表名
-- 当前实际数据：
-- interface1 -> test3
-- interface2 -> test4
-- interface3 -> test1
-- interface4 -> test5
-- interface5 -> test2

-- result_table字段可为空，为空时需要动态创建表
-- result_table字段可为自定义表名，不遵循固定命名规范

COMMENT ON COLUMN resource.result_table IS '结果表名，存储查询结果数据';
COMMENT ON COLUMN resource.need_schema IS '是否需要schema 0否/1是';
```

#### 12.4.3 任务指令表 param_id 字段说明
```sql
-- param_id字段类型为VARCHAR(50)，支持存储多个参数ID
-- 当一次查询涉及多个参数时，param_id存储逗号分隔的ID列表
-- 示例：'57,58,59' 表示关联了三个参数

COMMENT ON COLUMN task_command.param_id IS '关联task_param.param_id，多个逗号隔开';

-- remark字段也可用于存储关联信息
-- 实际数据示例：remark='57' 或 remark='57,58,59'
```

## 13. 版本历史

| 版本 | 日期 | 修改内容 | 作者 |
| --- | --- | --- | --- |
| 1.0 | 2026-04-21 | 初始版本 | - |
| 2.0 | 2026-04-23 | 1. 重构资源表结构<br>2. 新建字段元数据表<br>3. 设计后台任务处理程序<br>4. 动态结果表设计<br>5. 结果页动态展示设计<br>6. 后台管理设计 | - |
| 2.1 | 2026-04-23 | 1. 完善所有表字段（统一审计字段、delete_flag）<br>2. resource_param/resource_business增加主键id<br>3. resource表增加审计字段和delete_flag<br>4. dictionary表增加审计字段和delete_flag<br>5. resource_field_metadata表增加审计字段和delete_flag<br>6. 状态增加stopped（已停止）<br>7. 生成完整建表SQL和测试数据 | - |
| 2.2 | 2026-04-24 | 1. 新增business业务表，支持三级业务分类<br>2. 修改resource_business表，改为business_id关联方式<br>3. business表新增image字段（business_first_image、business_second_image）<br>4. business表description字段改为varchar(128)<br>5. business表sort字段改为int4类型<br>6. 完善接口设计模块：<br>   - 首页：拆分为第一层、第二层两个接口，支持image字段<br>   - 搜索页：拆分为获取查询类型下拉、获取资源列表两个接口，改用business_id查询<br>   - 任务页：新增停止任务、删除任务接口<br>   - 结果页：结果概览、结果数据分页查询、导出接口<br>7. 更新建表SQL和测试数据SQL，同步public0424.sql<br>8. 每个接口包含：功能说明、请求参数、响应示例、查询逻辑、SQL语句 | - |
| 2.3 | 2026-04-27 | 1. 同步最新数据库结构（public0427.sql）<br>2. task表新增xsp_user字段，用于存储用户信息JSON<br>3. task_command表param_id字段改为VARCHAR(50)类型，支持多个param_id逗号分隔<br>4. task_command表移除result_table字段（当前数据库实际结构）<br>5. resource表result_table字段改为可为NULL，调整字段顺序<br>6. 更新app_type字段说明，新增dy、batch_query等类型<br>7. 更新xsp_user字段JSON结构说明<br>8. 更新建表SQL与实际数据库保持一致 | - |
