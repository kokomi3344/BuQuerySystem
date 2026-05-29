-- 插入字典数据
-- 应用类型
INSERT INTO dictionary (type, code, name, create_time, update_time) VALUES 
('app_type', 'dy', '调用', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('app_type', 'wb', '旺步', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('app_type', 'bd', '本地', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('app_type', 'ks', '开赛', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('app_type', 'app5', '应用 5', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('app_type', 'app6', '应用 6', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('app_type', 'app7', '应用 7', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('app_type', 'app8', '应用 8', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('app_type', 'app9', '应用 9', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('app_type', 'app10', '应用 10', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT)
ON CONFLICT (type, code) DO NOTHING;

-- 查询类型
INSERT INTO dictionary (type, code, name, create_time, update_time) VALUES 
('query_type', 'phone', '手机号', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('query_type', 'account', '账号', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('query_type', 'id', 'ID', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('query_type', 'keyword', '关键词', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT)
ON CONFLICT (type, code) DO NOTHING;

-- 状态
INSERT INTO dictionary (type, code, name, create_time, update_time) VALUES 
('status', 'pending', '待处理', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('status', 'processing', '处理中', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('status', 'completed', '已完成', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('status', 'failed', '失败', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT)
ON CONFLICT (type, code) DO NOTHING;

-- 字段格式
INSERT INTO dictionary (type, code, name, create_time, update_time) VALUES 
('field_format', '-', '无格式', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('field_format', 'YYYY-MM-DD', '日期格式', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('field_format', 'YYYY-MM-DD HH:mm:ss', '日期时间格式', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('field_format', 'HH:mm:ss', '时间格式', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('field_format', '#,##0', '数字千分位', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('field_format', '#,##0.00', '数字千分位(两位小数)', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('field_format', '0.00%', '百分比格式', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('field_format', 'YYYY年MM月DD日', '中文日期格式', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT)
ON CONFLICT (type, code) DO NOTHING;

-- 格式化函数
INSERT INTO dictionary (type, code, name, create_time, update_time) VALUES 
('format_function', '-', '无', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('format_function', 'dateFormat', '日期格式化', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('format_function', 'numberFormat', '数字格式化', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('format_function', 'percentageFormat', '百分比格式化', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('format_function', 'hideMiddle', '中间隐藏', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('format_function', 'toUpperCase', '转大写', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('format_function', 'toLowerCase', '转小写', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT)
ON CONFLICT (type, code) DO NOTHING;

-- 插入测试任务数据
INSERT INTO task (app_type, task_name, create_user, create_time, status, total_result_count, remark) VALUES 
('dy', '手机号批量查询', 'admin', EXTRACT(EPOCH FROM NOW())::BIGINT - 7200, 'completed', 15, '批量查询手机号信息'),
('dy', '账号查询任务', 'user1', EXTRACT(EPOCH FROM NOW())::BIGINT - 14400, 'completed', 8, '查询账号相关信息'),
('wb', '旺步数据查询', 'admin', EXTRACT(EPOCH FROM NOW())::BIGINT - 21600, 'completed', 12, '旺步应用数据查询'),
('bd', '本地数据查询', 'user2', EXTRACT(EPOCH FROM NOW())::BIGINT - 28800, 'processing', 0, '本地应用数据查询'),
('ks', '开赛信息查询', 'user3', EXTRACT(EPOCH FROM NOW())::BIGINT - 36000, 'pending', 0, '开赛应用数据查询'),
('dy', '多条件查询任务', 'admin', EXTRACT(EPOCH FROM NOW())::BIGINT - 43200, 'completed', 20, '多条件组合查询'),
('wb', '旺步批量查询', 'user1', EXTRACT(EPOCH FROM NOW())::BIGINT - 50400, 'completed', 5, '旺步批量数据查询'),
('bd', '本地批量查询', 'user2', EXTRACT(EPOCH FROM NOW())::BIGINT - 57600, 'pending', 0, '本地批量数据查询'),
('ks', '开赛批量查询', 'user3', EXTRACT(EPOCH FROM NOW())::BIGINT - 64800, 'failed', 0, '开赛批量数据查询失败'),
('app5', '应用 5 查询', 'admin', EXTRACT(EPOCH FROM NOW())::BIGINT - 72000, 'completed', 25, '应用 5 数据查询');

-- 插入测试参数数据
INSERT INTO task_param (task_id, query_type, query_value, start_time, end_time, create_time) VALUES 
(1, 'phone', '13800138000', EXTRACT(EPOCH FROM NOW())::BIGINT - 86400, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 7200),
(1, 'phone', '13900139000', EXTRACT(EPOCH FROM NOW())::BIGINT - 86400, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 7200),
(1, 'phone', '13700137000', EXTRACT(EPOCH FROM NOW())::BIGINT - 86400, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 7200),
(2, 'account', 'user123', EXTRACT(EPOCH FROM NOW())::BIGINT - 172800, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 14400),
(2, 'account', 'user456', EXTRACT(EPOCH FROM NOW())::BIGINT - 172800, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 14400),
(3, 'id', 'WB123456', EXTRACT(EPOCH FROM NOW())::BIGINT - 259200, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 21600),
(3, 'keyword', '旺步关键词', EXTRACT(EPOCH FROM NOW())::BIGINT - 259200, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 21600),
(4, 'phone', '13600136000', EXTRACT(EPOCH FROM NOW())::BIGINT - 345600, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 28800),
(5, 'account', 'ksuser1', EXTRACT(EPOCH FROM NOW())::BIGINT - 432000, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 36000),
(6, 'phone', '13500135000', EXTRACT(EPOCH FROM NOW())::BIGINT - 518400, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 43200),
(6, 'account', 'multiuser1', EXTRACT(EPOCH FROM NOW())::BIGINT - 518400, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 43200),
(6, 'id', 'DY789012', EXTRACT(EPOCH FROM NOW())::BIGINT - 518400, EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT - 43200);

-- 插入测试指令数据
INSERT INTO task_command (op_id, task_id, param_id, query_type, query_value, status, result_count, dispatch_time, complete_time, create_time) VALUES 
('OP001', 1, 1, 'phone', '13800138000', 'completed', 5, EXTRACT(EPOCH FROM NOW())::BIGINT - 3600, EXTRACT(EPOCH FROM NOW())::BIGINT - 1800, EXTRACT(EPOCH FROM NOW())::BIGINT - 7200),
('OP002', 1, 2, 'phone', '13900139000', 'completed', 6, EXTRACT(EPOCH FROM NOW())::BIGINT - 3600, EXTRACT(EPOCH FROM NOW())::BIGINT - 1700, EXTRACT(EPOCH FROM NOW())::BIGINT - 7200),
('OP003', 1, 3, 'phone', '13700137000', 'completed', 4, EXTRACT(EPOCH FROM NOW())::BIGINT - 3600, EXTRACT(EPOCH FROM NOW())::BIGINT - 1600, EXTRACT(EPOCH FROM NOW())::BIGINT - 7200),
('OP004', 2, 4, 'account', 'user123', 'completed', 3, EXTRACT(EPOCH FROM NOW())::BIGINT - 7200, EXTRACT(EPOCH FROM NOW())::BIGINT - 3600, EXTRACT(EPOCH FROM NOW())::BIGINT - 14400),
('OP005', 2, 5, 'account', 'user456', 'completed', 5, EXTRACT(EPOCH FROM NOW())::BIGINT - 7200, EXTRACT(EPOCH FROM NOW())::BIGINT - 3500, EXTRACT(EPOCH FROM NOW())::BIGINT - 14400),
('OP006', 3, 6, 'id', 'WB123456', 'completed', 8, EXTRACT(EPOCH FROM NOW())::BIGINT - 10800, EXTRACT(EPOCH FROM NOW())::BIGINT - 7200, EXTRACT(EPOCH FROM NOW())::BIGINT - 21600),
('OP007', 3, 7, 'keyword', '旺步关键词', 'completed', 4, EXTRACT(EPOCH FROM NOW())::BIGINT - 10800, EXTRACT(EPOCH FROM NOW())::BIGINT - 7100, EXTRACT(EPOCH FROM NOW())::BIGINT - 21600),
('OP008', 4, 8, 'phone', '13600136000', 'processing', 0, EXTRACT(EPOCH FROM NOW())::BIGINT - 14400, NULL, EXTRACT(EPOCH FROM NOW())::BIGINT - 28800),
('OP009', 5, 9, 'account', 'ksuser1', 'pending', 0, NULL, NULL, EXTRACT(EPOCH FROM NOW())::BIGINT - 36000),
('OP010', 6, 10, 'phone', '13500135000', 'completed', 7, EXTRACT(EPOCH FROM NOW())::BIGINT - 21600, EXTRACT(EPOCH FROM NOW())::BIGINT - 14400, EXTRACT(EPOCH FROM NOW())::BIGINT - 43200),
('OP011', 6, 11, 'account', 'multiuser1', 'completed', 8, EXTRACT(EPOCH FROM NOW())::BIGINT - 21600, EXTRACT(EPOCH FROM NOW())::BIGINT - 14300, EXTRACT(EPOCH FROM NOW())::BIGINT - 43200),
('OP012', 6, 12, 'id', 'DY789012', 'completed', 5, EXTRACT(EPOCH FROM NOW())::BIGINT - 21600, EXTRACT(EPOCH FROM NOW())::BIGINT - 14200, EXTRACT(EPOCH FROM NOW())::BIGINT - 43200),
('OP013', 7, NULL, 'phone', '13400134000', 'completed', 2, EXTRACT(EPOCH FROM NOW())::BIGINT - 25200, EXTRACT(EPOCH FROM NOW())::BIGINT - 18000, EXTRACT(EPOCH FROM NOW())::BIGINT - 50400),
('OP014', 7, NULL, 'phone', '13300133000', 'completed', 3, EXTRACT(EPOCH FROM NOW())::BIGINT - 25200, EXTRACT(EPOCH FROM NOW())::BIGINT - 17900, EXTRACT(EPOCH FROM NOW())::BIGINT - 50400),
('OP015', 8, NULL, 'account', 'bduser1', 'pending', 0, NULL, NULL, EXTRACT(EPOCH FROM NOW())::BIGINT - 57600),
('OP016', 9, NULL, 'id', 'KS999999', 'failed', 0, EXTRACT(EPOCH FROM NOW())::BIGINT - 32400, EXTRACT(EPOCH FROM NOW())::BIGINT - 25200, EXTRACT(EPOCH FROM NOW())::BIGINT - 64800);

-- 插入测试结果数据
INSERT INTO result_interface1 (task_id, op_id, interface_id, data_type, field1, field2, field3, field4, field5, create_time) VALUES 
(1, 'OP001', 'interface1', 'zc', '转成信息 1', '数据值 1', '状态 1', '时间 1', '备注 1', EXTRACT(EPOCH FROM NOW())::BIGINT - 1800),
(1, 'OP001', 'interface1', 'zc', '转成信息 2', '数据值 2', '状态 2', '时间 2', '备注 2', EXTRACT(EPOCH FROM NOW())::BIGINT - 1700),
(1, 'OP001', 'interface1', 'dl', '店里信息 1', '地址 1', '电话 1', '营业时间 1', '评分 1', EXTRACT(EPOCH FROM NOW())::BIGINT - 1600),
(1, 'OP002', 'interface1', 'zc', '转成信息 3', '数据值 3', '状态 3', '时间 3', '备注 3', EXTRACT(EPOCH FROM NOW())::BIGINT - 1700),
(1, 'OP002', 'interface1', 'dl', '店里信息 2', '地址 2', '电话 2', '营业时间 2', '评分 2', EXTRACT(EPOCH FROM NOW())::BIGINT - 1500),
(1, 'OP002', 'interface1', 'ql', '起来信息 1', '状态 1', '时间 1', '来源 1', '备注 1', EXTRACT(EPOCH FROM NOW())::BIGINT - 1400),
(2, 'OP004', 'interface1', 'zc', '转成信息 4', '数据值 4', '状态 4', '时间 4', '备注 4', EXTRACT(EPOCH FROM NOW())::BIGINT - 3600),
(2, 'OP004', 'interface1', 'dl', '店里信息 3', '地址 3', '电话 3', '营业时间 3', '评分 3', EXTRACT(EPOCH FROM NOW())::BIGINT - 3500),
(3, 'OP006', 'interface1', 'zc', '转成信息 5', '数据值 5', '状态 5', '时间 5', '备注 5', EXTRACT(EPOCH FROM NOW())::BIGINT - 7200),
(3, 'OP006', 'interface1', 'plfb', '频率分布 1', '频次 100', '百分比 50%', '排名 1', '备注 1', EXTRACT(EPOCH FROM NOW())::BIGINT - 7100);

INSERT INTO result_interface2 (task_id, op_id, interface_id, data_type, field1, field2, field3, field4, field5, create_time) VALUES 
(1, 'OP001', 'interface2', 'zc', '接口 2 数据 1', '值 1', '类型 1', '来源 1', '时间 1', EXTRACT(EPOCH FROM NOW())::BIGINT - 1800),
(1, 'OP002', 'interface2', 'dl', '接口 2 数据 2', '值 2', '类型 2', '来源 2', '时间 2', EXTRACT(EPOCH FROM NOW())::BIGINT - 1700),
(2, 'OP004', 'interface2', 'zc', '接口 2 数据 3', '值 3', '类型 3', '来源 3', '时间 3', EXTRACT(EPOCH FROM NOW())::BIGINT - 3600),
(6, 'OP010', 'interface2', 'zc', '接口 2 数据 4', '值 4', '类型 4', '来源 4', '时间 4', EXTRACT(EPOCH FROM NOW())::BIGINT - 14400);

INSERT INTO result_interface3 (task_id, op_id, interface_id, data_type, field1, field2, field3, field4, field5, create_time) VALUES 
(1, 'OP001', 'interface3', 'plfb', '频率分布 1', '频次 100', '百分比 50%', '排名 1', '备注 1', EXTRACT(EPOCH FROM NOW())::BIGINT - 1800),
(3, 'OP006', 'interface3', 'plfb', '频率分布 2', '频次 80', '百分比 40%', '排名 2', '备注 2', EXTRACT(EPOCH FROM NOW())::BIGINT - 7200),
(6, 'OP010', 'interface3', 'plfb', '频率分布 3', '频次 60', '百分比 30%', '排名 3', '备注 3', EXTRACT(EPOCH FROM NOW())::BIGINT - 14400);

INSERT INTO keyword_resource (keyword, resource_code, resource_name, create_time, update_time) VALUES 
('phone', 'interface1', '接口1', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('phone', 'interface2', '接口2', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('phone', 'interface3', '接口3', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('account', 'interface1', '接口1', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('account', 'interface2', '接口2', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('id', 'interface1', '接口1', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('id', 'interface3', '接口3', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('keyword', 'interface2', '接口2', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT),
('keyword', 'interface3', '接口3', EXTRACT(EPOCH FROM NOW())::BIGINT, EXTRACT(EPOCH FROM NOW())::BIGINT)
ON CONFLICT (keyword, resource_code) DO NOTHING;