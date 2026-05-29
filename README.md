# 查询系统项目说明

## 项目结构

```
buquery0421/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/buquery/
│       │       ├── BuQueryApplication.java          # Spring Boot 主应用类
│       │       ├── common/                          # 公共类
│       │       │   ├── ApiResult.java               # 统一返回结果
│       │       │   ├── BusinessException.java       # 业务异常
│       │       │   ├── GlobalExceptionHandler.java  # 全局异常处理
│       │       │   └── Page.java                    # 分页类
│       │       ├── controller/                      # 控制器层
│       │       │   ├── DictionaryController.java    # 字典控制器
│       │       │   ├── TaskController.java          # 任务控制器
│       │       │   └── ResultController.java        # 结果控制器
│       │       ├── service/                         # 服务层
│       │       │   ├── DictionaryService.java       # 字典服务接口
│       │       │   ├── TaskService.java             # 任务服务接口
│       │       │   ├── ResultService.java           # 结果服务接口
│       │       │   └── impl/                        # 服务实现
│       │       │       ├── DictionaryServiceImpl.java
│       │       │       ├── TaskServiceImpl.java
│       │       │       └── ResultServiceImpl.java
│       │       ├── dao/                             # 数据访问层
│       │       │   ├── DictionaryDao.java           # 字典 DAO
│       │       │   ├── TaskDao.java                 # 任务 DAO
│       │       │   └── ResultDao.java               # 结果 DAO
│       │       └── entity/                          # 实体类
│       │           ├── DictionaryEntity.java        # 字典实体
│       │           ├── TaskEntity.java              # 任务实体
│       │           └── ResultEntity.java            # 结果实体
│       └── resources/
│           ├── static/                              # 静态资源
│           │   ├── index.html                       # 首页
│           │   ├── search.html                      # 搜索页
│           │   ├── task.html                        # 任务页
│           │   ├── result.html                      # 结果详情页
│           │   ├── css/                             # CSS 样式
│           │   │   ├── index.css
│           │   │   ├── search.css
│           │   │   ├── task.css
│           │   │   └── result.css
│           │   └── js/                              # JavaScript
│           │       ├── index.js
│           │       ├── search.js
│           │       ├── task.js
│           │       └── result.js
│           ├── sql/                                 # SQL 脚本
│           │   ├── schema.sql                       # 建表脚本
│           │   └── data.sql                         # 测试数据
│           └── application.properties               # 配置文件
└── pom.xml                                          # Maven 配置
```

## 技术栈

- 后端：Spring Boot 2.7.15 + JDK 1.8
- 数据库：PostgreSQL
- 前端：原生 HTML + CSS + JavaScript
- 构建工具：Maven

## 数据库配置

修改 `src/main/resources/application.properties` 中的数据库连接信息：

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/buquery
spring.datasource.username=postgres
spring.datasource.password=postgres
```

## 部署步骤

### 1. 创建数据库

```sql
CREATE DATABASE buquery;
```

### 2. 执行建表脚本

在 PostgreSQL 中执行 `src/main/resources/sql/schema.sql` 文件中的 SQL 语句。

### 3. 插入测试数据

在 PostgreSQL 中执行 `src/main/resources/sql/data.sql` 文件中的 SQL 语句。

### 4. 编译项目

```bash
mvn clean package
```

### 5. 运行项目

```bash
java -jar target/buquery-system-1.0.0.jar
```

或者使用 Maven 运行：

```bash
mvn spring-boot:run
```

### 6. 访问系统

打开浏览器访问：http://localhost:8080/index.html

## API 接口

### 字典接口

- GET /api/dictionary/list?type={type} - 获取字典列表

### 任务接口

- POST /api/task/create - 创建任务
- GET /api/task/list?pageNo={pageNo}&pageItems={pageItems}&appType={appType}&status={status}&startTime={startTime}&endTime={endTime} - 获取任务列表
- GET /api/task/detail?taskId={taskId} - 获取任务详情

### 结果接口

- GET /api/result/list?taskId={taskId}&interfaceId={interfaceId}&dataType={dataType}&pageNo={pageNo}&pageItems={pageItems} - 获取结果列表
- GET /api/result/detail?taskId={taskId}&interfaceId={interfaceId}&resultId={resultId} - 获取结果详情

## 数据表说明

### dictionary (字典表)

存储应用类型、查询类型、状态等字典数据的中文翻译。

### task (任务表)

存储查询任务信息，包括应用类型、查询类型、查询值、时间戳、状态等。

### result_interface* (结果表)

按接口 ID 命名的多个结果表，存储查询结果的详细信息。

## 注意事项

1. 时间字段使用时间戳（BIGINT）存储
2. 字典值存储编码，查询时关联字典表翻译为中文
3. 结果表按接口 ID 分开存储，支持多个不同的接口
4. 所有接口返回统一格式：ApiResult
5. 异常处理：DAO 抛 SQLException -> Service 捕获并抛 BusinessException -> Controller 捕获并返回错误信息