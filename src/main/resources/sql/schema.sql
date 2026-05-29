-- 创建字典表
CREATE TABLE IF NOT EXISTS dictionary (
    id SERIAL PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(50) NOT NULL,
    create_time BIGINT NOT NULL,
    update_time BIGINT NOT NULL,
    UNIQUE (type, code)
);

-- 创建任务表（任务列表使用）
CREATE TABLE IF NOT EXISTS task (
    id SERIAL PRIMARY KEY,
    app_type VARCHAR(20) NOT NULL,
    task_name VARCHAR(100) NOT NULL,
    create_user VARCHAR(50) NOT NULL,
    create_time BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    total_result_count INTEGER DEFAULT 0,
    remark TEXT
);

-- 创建参数表（任务关联的所有参数）
CREATE TABLE IF NOT EXISTS task_param (
    id SERIAL PRIMARY KEY,
    task_id INTEGER NOT NULL,
    query_type VARCHAR(20) NOT NULL,
    query_value VARCHAR(255) NOT NULL,
    resource_code VARCHAR(255),
    start_time BIGINT,
    end_time BIGINT,
    create_time BIGINT NOT NULL
);

-- 创建指令表（记录单个参数的状态）
CREATE TABLE IF NOT EXISTS task_command (
    id SERIAL PRIMARY KEY,
    op_id VARCHAR(50) NOT NULL,
    task_id INTEGER NOT NULL,
    param_id INTEGER NOT NULL,
    query_type VARCHAR(20) NOT NULL,
    query_value VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pending',
    result_count INTEGER DEFAULT 0,
    dispatch_time BIGINT,
    complete_time BIGINT,
    create_time BIGINT NOT NULL,
    error_msg TEXT
);

-- 创建结果表（按接口 ID 命名）
CREATE TABLE IF NOT EXISTS result_interface1 (
    id SERIAL PRIMARY KEY,
    task_id INTEGER NOT NULL,
    op_id VARCHAR(50) NOT NULL,
    interface_id VARCHAR(50) NOT NULL,
    data_type VARCHAR(20) NOT NULL,
    field1 VARCHAR(255),
    field2 VARCHAR(255),
    field3 VARCHAR(255),
    field4 VARCHAR(255),
    field5 VARCHAR(255),
    create_time BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS result_interface2 (
    id SERIAL PRIMARY KEY,
    task_id INTEGER NOT NULL,
    op_id VARCHAR(50) NOT NULL,
    interface_id VARCHAR(50) NOT NULL,
    data_type VARCHAR(20) NOT NULL,
    field1 VARCHAR(255),
    field2 VARCHAR(255),
    field3 VARCHAR(255),
    field4 VARCHAR(255),
    field5 VARCHAR(255),
    create_time BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS result_interface3 (
    id SERIAL PRIMARY KEY,
    task_id INTEGER NOT NULL,
    op_id VARCHAR(50) NOT NULL,
    interface_id VARCHAR(50) NOT NULL,
    data_type VARCHAR(20) NOT NULL,
    field1 VARCHAR(255),
    field2 VARCHAR(255),
    field3 VARCHAR(255),
    field4 VARCHAR(255),
    field5 VARCHAR(255),
    create_time BIGINT NOT NULL
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_task_app_type ON task(app_type);
CREATE INDEX IF NOT EXISTS idx_task_status ON task(status);
CREATE INDEX IF NOT EXISTS idx_task_create_time ON task(create_time);
CREATE INDEX IF NOT EXISTS idx_task_param_task_id ON task_param(task_id);
CREATE INDEX IF NOT EXISTS idx_task_command_task_id ON task_command(task_id);
CREATE INDEX IF NOT EXISTS idx_task_command_op_id ON task_command(op_id);
CREATE INDEX IF NOT EXISTS idx_task_command_status ON task_command(status);
CREATE INDEX IF NOT EXISTS idx_result_task_id ON result_interface1(task_id);
CREATE INDEX IF NOT EXISTS idx_result_op_id ON result_interface1(op_id);
CREATE INDEX IF NOT EXISTS idx_result_data_type ON result_interface1(data_type);

CREATE TABLE IF NOT EXISTS keyword_resource (
    id SERIAL PRIMARY KEY,
    keyword VARCHAR(50) NOT NULL,
    resource_code VARCHAR(50) NOT NULL,
    resource_name VARCHAR(100) NOT NULL,
    create_time BIGINT NOT NULL,
    update_time BIGINT NOT NULL,
    UNIQUE (keyword, resource_code)
);

CREATE INDEX IF NOT EXISTS idx_keyword_resource_keyword ON keyword_resource(keyword);