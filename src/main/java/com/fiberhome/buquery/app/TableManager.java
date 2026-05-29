package com.fiberhome.buquery.app;

import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 表管理器
 * 负责动态管理数据库结果表结构
 * 核心功能：
 * 1. 检查结果表是否存在
 * 2. 根据接口返回的字段动态创建表
 * 3. 动态添加新字段到已存在的表
 * 4. 将结果数据插入到结果表
 * 所有表都包含基础字段：id（主键）、task_id、op_id、create_time
 */
@Component
public class TableManager {

    private static final Logger logger = LoggerFactory.getLogger(TableManager.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 检查表是否存在
     * 查询information_schema.tables系统表判断表是否存在
     * @param tableName 表名
     * @return true表示存在，false表示不存在
     */
    public boolean tableExists(String tableName) {
        String sql = "SELECT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_schema = 'public' AND table_name = ?)";
        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, tableName);
        return exists != null && exists;
    }

    /**
     * 创建结果表
     * 根据字段元数据列表动态创建表结构
     * 表结构包含：
     * - id: 自增主键
     * - task_id: 任务ID
     * - op_id: 指令ID
     * - create_time: 创建时间
     * - 其他动态字段（根据接口返回的字段定义）
     * @param resultTable 表名
     * @param fields 字段元数据列表
     */
    public void createTable(String resultTable, List<ResourceFieldMetadataEntity> fields) {
        if (tableExists(resultTable)) {
            logger.info("表已存在，无需创建: {}", resultTable);
            return;
        }

        try {
            StringBuilder sql = new StringBuilder();
            sql.append("CREATE TABLE ").append(resultTable).append(" (");
            sql.append("id SERIAL PRIMARY KEY, ");
            sql.append("task_id INT, ");
            sql.append("op_id INT, ");
            sql.append("create_time BIGINT");

            if (fields != null) {
                for (ResourceFieldMetadataEntity field : fields) {
                    String columnDef = buildColumnDefinition(field);
                    sql.append(", ").append(columnDef);
                }
            }

            sql.append(")");

            logger.info("创建结果表: {}", sql);
            jdbcTemplate.execute(sql.toString());
            logger.info("结果表创建成功: {}", resultTable);

        } catch (Exception e) {
            logger.error("创建结果表失败: {}", resultTable, e);
            throw new RuntimeException("创建结果表失败: " + resultTable, e);
        }
    }

    /**
     * 修改表结构（添加新字段）
     * 遍历新字段列表，检查每个字段是否已存在
     * 如果字段不存在，则使用ALTER TABLE ADD COLUMN添加
     * @param resultTable 表名
     * @param newFields 新字段元数据列表
     */
    public void alterTable(String resultTable, List<ResourceFieldMetadataEntity> newFields) {
        if (!tableExists(resultTable)) {
            logger.warn("表不存在，无法修改: {}", resultTable);
            return;
        }

        try {
            for (ResourceFieldMetadataEntity field : newFields) {
                String fieldName = field.getFieldNameEn();
                
                if (columnExists(resultTable, fieldName)) {
                    logger.info("字段已存在，无需添加: {}.{}", resultTable, fieldName);
                    continue;
                }

                String columnDef = buildColumnDefinition(field);
                String alterSql = "ALTER TABLE " + resultTable + " ADD COLUMN " + columnDef;
                
                logger.info("添加字段: {}", alterSql);
                jdbcTemplate.execute(alterSql);
                logger.info("字段添加成功: {}.{}", resultTable, fieldName);
            }
        } catch (Exception e) {
            logger.error("修改表结构失败: {}", resultTable, e);
            throw new RuntimeException("修改表结构失败: " + resultTable, e);
        }
    }

    /**
     * 检查字段是否存在
     * 查询information_schema.columns系统表判断字段是否存在
     * @param tableName 表名
     * @param columnName 字段名
     * @return true表示存在，false表示不存在
     */
    private boolean columnExists(String tableName, String columnName) {
        String sql = "SELECT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'public' AND table_name = ? AND column_name = ?)";
        Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, tableName, columnName);
        return exists != null && exists;
    }

    /**
     * 构建字段定义SQL
     * 根据字段元数据中的类型信息，转换为PostgreSQL数据库类型
     * 支持的类型映射：
     * - int/integer -> INT
     * - bigint -> BIGINT
     * - text -> TEXT
     * - double/decimal -> DECIMAL(10,2)
     * - boolean -> BOOLEAN
     * - 其他 -> VARCHAR(255)
     * @param field 字段元数据实体
     * @return 字段定义SQL片段，如 "field_name VARCHAR(255)"
     */
    private String buildColumnDefinition(ResourceFieldMetadataEntity field) {
        String fieldName = field.getFieldNameEn();
        String fieldType = field.getFieldType();

        String dbType;
        switch (fieldType != null ? fieldType.toLowerCase() : "varchar") {
            case "int":
            case "integer":
                dbType = "INT";
                break;
            case "bigint":
                dbType = "BIGINT";
                break;
            case "text":
                dbType = "TEXT";
                break;
            case "double":
            case "decimal":
                dbType = "DECIMAL(10,2)";
                break;
            case "boolean":
                dbType = "BOOLEAN";
                break;
            default:
                dbType = "VARCHAR(255)";
        }

        return fieldName + " " + dbType;
    }

    /**
     * 插入数据到结果表
     * 动态构建INSERT SQL，包含task_id、op_id、create_time和所有数据字段
     * @param resultTable 表名
     * @param taskId 任务ID
     * @param opId 指令ID
     * @param data 数据Map，key为字段名，value为字段值
     */
    public void insertData(String resultTable, Integer taskId, Integer opId, java.util.Map<String, Object> data) {
        if (!tableExists(resultTable)) {
            logger.warn("表不存在，无法插入数据: {}", resultTable);
            return;
        }

        try {
            StringBuilder columns = new StringBuilder("task_id, op_id, create_time");
            StringBuilder values = new StringBuilder("?, ?, ?");
            java.util.List<Object> params = new java.util.ArrayList<>();
            params.add(taskId);
            params.add(opId);
            params.add(System.currentTimeMillis() / 1000);

            if (data != null) {
                for (java.util.Map.Entry<String, Object> entry : data.entrySet()) {
                    columns.append(", ").append(entry.getKey());
                    values.append(", ?");
                    params.add(entry.getValue());
                }
            }

            String sql = "INSERT INTO " + resultTable + " (" + columns + ") VALUES (" + values + ")";
            logger.info("插入数据: {}", sql);
            jdbcTemplate.update(sql, params.toArray());
            logger.info("数据插入成功: {}", resultTable);

        } catch (Exception e) {
            logger.error("插入数据失败: {}", resultTable, e);
            throw new RuntimeException("插入数据失败: " + resultTable, e);
        }
    }
}
