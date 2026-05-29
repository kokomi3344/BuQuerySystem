package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 结果数据访问对象
 * 负责动态结果表的创建、数据保存、查询和删除操作
 * 根据资源元数据动态构建SQL，支持不同资源的数据存储需求
 */
@Repository
public class ResultDao {

    private static final Logger logger = LoggerFactory.getLogger(ResultDao.class);

    /** Spring JDBC模板，用于执行数据库操作 */
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 资源字段元数据DAO，用于获取字段定义 */
    @Autowired
    private ResourceFieldMetadataDao metadataDao;

    /**
     * 保存结果数据到动态结果表
     * 根据资源码获取字段元数据，动态构建INSERT语句
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     * @param taskId 任务ID
     * @param opId 操作ID
     * @param data 结果数据映射，键为字段名，值为字段值
     * @throws SQLException SQL执行异常
     */
    public void saveResult(String resultTable, String resourceCode, Integer taskId, Integer opId, Map<String, Object> data) throws SQLException {
        if (resultTable == null || resultTable.isEmpty()) {
            logger.error("结果表名为空，无法保存结果");
            return;
        }
        
        List<ResourceFieldMetadataEntity> fields = metadataDao.getByResourceCode(resourceCode);
        
        StringBuilder columns = new StringBuilder("task_id, op_id, create_time");
        StringBuilder values = new StringBuilder("?, ?, ?");
        List<Object> params = new ArrayList<>();
        params.add(taskId);
        params.add(opId);
        params.add(System.currentTimeMillis() / 1000);

        for (ResourceFieldMetadataEntity field : fields) {
            columns.append(", ").append(field.getFieldNameEn());
            values.append(", ?");
            Object value = data.get(field.getFieldNameEn());
            params.add(value);
        }

        String sql = "INSERT INTO " + resultTable + " (" + columns + ") VALUES (" + values + ")";
        if (taskId % 100 == 0) {
            logger.info("保存结果数据: resultTable={}, taskId={}, opId={}", resultTable, taskId, opId);
        }
        jdbcTemplate.update(sql, params.toArray());
    }

    /**
     * 分页查询结果数据
     * 根据资源码获取需要展示的字段元数据，构建SELECT语句
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     * @param taskId 任务ID
     * @param page 分页对象，包含页码和每页条数
     * @return 结果数据列表
     * @throws SQLException SQL执行异常
     */
    public List<Map<String, Object>> getResultList(String resultTable, String resourceCode, Integer taskId, Page page) throws SQLException {
        if (resultTable == null || resultTable.isEmpty()) {
            logger.error("结果表名为空，无法查询结果");
            return new ArrayList<>();
        }
        
        List<ResourceFieldMetadataEntity> fields = metadataDao.getDisplayByResourceCode(resourceCode);
        
        StringBuilder fieldList = new StringBuilder("id, task_id, op_id");
        for (ResourceFieldMetadataEntity field : fields) {
            fieldList.append(", ").append(field.getFieldNameEn());
        }

        String sql = "SELECT " + fieldList + " FROM " + resultTable + " WHERE task_id = ? ORDER BY create_time DESC LIMIT ? OFFSET ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}, pageItems={}, offset={}", taskId, page.getPageItems(), page.getOffset());
        return jdbcTemplate.queryForList(sql, taskId, page.getPageItems(), page.getOffset());
    }

    /**
     * 查询结果数据总数
     * 
     * @param resultTable 结果表名
     * @param taskId 任务ID
     * @return 结果数据总数
     * @throws SQLException SQL执行异常
     */
    public long getResultCount(String resultTable, Integer taskId) throws SQLException {
        if (resultTable == null || resultTable.isEmpty()) {
            return 0;
        }
        String sql = "SELECT COUNT(*) FROM " + resultTable + " WHERE task_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}", taskId);
        Long count = jdbcTemplate.queryForObject(sql, Long.class, taskId);
        return count != null ? count : 0;
    }

    /**
     * 动态查询结果数据
     * 支持指定字段列表查询，如果未指定则使用元数据中配置的展示字段
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     * @param taskId 任务ID
     * @param fields 要查询的字段列表，为null或空时查询默认字段
     * @param page 分页对象
     * @return 结果数据列表
     * @throws SQLException SQL执行异常
     */
    public List<Map<String, Object>> queryDynamic(String resultTable, String resourceCode, Integer taskId, List<String> fields, Page page) throws SQLException {
        if (resultTable == null || resultTable.isEmpty()) {
            return new ArrayList<>();
        }
        StringBuilder sql = new StringBuilder("SELECT ");
        
        if (fields != null && !fields.isEmpty()) {
            sql.append(String.join(", ", fields));
        } else {
            List<ResourceFieldMetadataEntity> metadataFields = metadataDao.getDisplayByResourceCode(resourceCode);
            if (metadataFields.isEmpty()) {
                sql.append("*");
            } else {
                StringBuilder fieldList = new StringBuilder("id, task_id, op_id");
                for (ResourceFieldMetadataEntity field : metadataFields) {
                    fieldList.append(", ").append(field.getFieldNameEn());
                }
                sql.append(fieldList);
            }
        }
        
        sql.append(" FROM ").append(resultTable).append(" WHERE task_id = ? ORDER BY create_time DESC LIMIT ? OFFSET ?");
        
        logger.info("SQL: {}", sql.toString());
        logger.info("参数: taskId={}, pageItems={}, offset={}", taskId, page.getPageItems(), page.getOffset());
        return jdbcTemplate.queryForList(sql.toString(), taskId, page.getPageItems(), page.getOffset());
    }

    /**
     * 根据任务ID删除结果数据
     * 
     * @param resultTable 结果表名
     * @param taskId 任务ID
     * @throws SQLException SQL执行异常
     */
    public void deleteByTaskId(String resultTable, Integer taskId) throws SQLException {
        if (resultTable == null || resultTable.isEmpty()) {
            return;
        }
        String sql = "DELETE FROM " + resultTable + " WHERE task_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}", taskId);
        jdbcTemplate.update(sql, taskId);
    }

    /**
     * 检查表是否存在
     * 通过查询information_schema.tables判断表是否已创建
     * 
     * @param tableName 表名
     * @return 表是否存在
     */
    public boolean tableExists(String tableName) {
        try {
            String sql = "SELECT EXISTS (SELECT 1 FROM information_schema.tables WHERE table_name = ?)";
            logger.info("检查表是否存在: {}", tableName);
            Boolean exists = jdbcTemplate.queryForObject(sql, Boolean.class, tableName.toLowerCase());
            logger.info("表 {} 存在: {}", tableName, exists);
            return exists != null && exists;
        } catch (Exception e) {
            logger.error("检查表是否存在失败: {}", tableName, e);
            return false;
        }
    }

    /**
     * 创建动态结果表
     * 根据资源字段元数据创建表结构，包含序列创建、表创建和索引创建
     * 表结构包含基础字段(id, task_id, op_id, create_time)和资源自定义字段
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     * @param fields 字段元数据列表
     * @throws SQLException SQL执行异常
     */
    public void createResultTable(String resultTable, String resourceCode, List<ResourceFieldMetadataEntity> fields) throws SQLException {
        String sequenceName = resultTable + "_id_seq";
        
        StringBuilder sql = new StringBuilder();
        sql.append("CREATE SEQUENCE IF NOT EXISTS ").append(sequenceName).append(" INCREMENT 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1; ");
        sql.append("CREATE TABLE IF NOT EXISTS ").append(resultTable).append(" (");
        sql.append("id INT PRIMARY KEY DEFAULT nextval('").append(sequenceName).append("'::regclass), ");
        sql.append("task_id INT NOT NULL, ");
        sql.append("op_id INT NOT NULL, ");
        
        for (ResourceFieldMetadataEntity field : fields) {
            String dbType = mapFieldType(field.getFieldType());
            sql.append(field.getFieldNameEn()).append(" ").append(dbType).append(", ");
        }
        
        sql.append("create_time BIGINT NOT NULL); ");
        sql.append("CREATE INDEX IF NOT EXISTS idx_").append(resultTable).append("_task_id ON ").append(resultTable).append("(task_id); ");
        sql.append("CREATE INDEX IF NOT EXISTS idx_").append(resultTable).append("_op_id ON ").append(resultTable).append("(op_id);");
        
        logger.info("创建结果表 SQL: {}", sql.toString());
        jdbcTemplate.execute(sql.toString());
        logger.info("结果表 {} 创建成功", resultTable);
    }

    /**
     * 映射字段类型到数据库类型
     * 将元数据中的字段类型转换为PostgreSQL数据库类型
     * 
     * @param fieldType 字段类型字符串
     * @return 对应的数据库类型
     */
    private String mapFieldType(String fieldType) {
        if (fieldType == null) {
            return "VARCHAR(255)";
        }
        switch (fieldType.toLowerCase()) {
            case "int":
            case "integer":
                return "INT";
            case "bigint":
            case "long":
                return "BIGINT";
            case "text":
                return "TEXT";
            case "varchar":
            default:
                return "VARCHAR(255)";
        }
    }

    /**
     * 查询任务的所有结果数据（不分页）
     * 根据资源码获取需要展示的字段元数据，构建SELECT语句
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     * @param taskId 任务ID
     * @return 所有结果数据列表
     * @throws SQLException SQL执行异常
     */
    public List<Map<String, Object>> getAllResultList(String resultTable, String resourceCode, Integer taskId) throws SQLException {
        if (resultTable == null || resultTable.isEmpty()) {
            logger.error("结果表名为空，无法查询结果");
            return new ArrayList<>();
        }
        
        List<ResourceFieldMetadataEntity> fields = metadataDao.getDisplayByResourceCode(resourceCode);
        
        StringBuilder fieldList = new StringBuilder("id, task_id, op_id");
        for (ResourceFieldMetadataEntity field : fields) {
            fieldList.append(", ").append(field.getFieldNameEn());
        }

        String sql = "SELECT " + fieldList + " FROM " + resultTable + " WHERE task_id = ? ORDER BY create_time DESC";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}", taskId);
        return jdbcTemplate.queryForList(sql, taskId);
    }
}
