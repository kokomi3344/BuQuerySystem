package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.ResultInterface3Entity;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 接口3结果数据访问对象
 * 负责接口3结果数据的创建、查询和统计操作
 */
@Repository
public class ResultInterface3Dao {

    private static final Logger logger = LoggerFactory.getLogger(ResultInterface3Dao.class);

    /** Spring JDBC模板，用于执行数据库操作 */
    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 创建接口3结果记录
     * 
     * @param result 接口3结果实体
     * @return 新创建记录的ID
     * @throws SQLException SQL执行异常
     */
    public Integer createResult(ResultInterface3Entity result) throws SQLException {
        String sql = "INSERT INTO result_interface3 (task_id, op_id, interface_id, data_type, field1, field2, field3, field4, field5, create_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}, opId={}, interfaceId={}, dataType={}, field1={}, field2={}, field3={}, field4={}, field5={}, createTime={}",
                result.getTaskId(), result.getOpId(), result.getInterfaceId(), result.getDataType(),
                result.getField1(), result.getField2(), result.getField3(), result.getField4(),
                result.getField5(), result.getCreateTime());
        return jdbcTemplate.queryForObject(sql, Integer.class,
                result.getTaskId(),
                result.getOpId(),
                result.getInterfaceId(),
                result.getDataType(),
                result.getField1(),
                result.getField2(),
                result.getField3(),
                result.getField4(),
                result.getField5(),
                result.getCreateTime());
    }

    /**
     * 根据任务ID分页查询接口3结果数据
     * 
     * @param page 分页对象，包含页码和每页条数
     * @param taskId 任务ID
     * @return 接口3结果数据列表
     * @throws SQLException SQL执行异常
     */
    public List<ResultInterface3Entity> getResultsByTaskId(Page page, Integer taskId) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT id, task_id as taskId, op_id as opId, interface_id as interfaceId, data_type as dataType, field1, field2, field3, field4, field5, create_time as createTime FROM result_interface3 WHERE task_id = ? ORDER BY create_time DESC");
        List<Object> params = new ArrayList<>();
        params.add(taskId);

        if (page != null) {
            sql.append(" LIMIT ? OFFSET ?");
            params.add(page.getPageItems());
            params.add(page.getOffset());
        }

        logger.info("SQL: {}", sql.toString());
        logger.info("参数: {}", params);

        return jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
            ResultInterface3Entity entity = new ResultInterface3Entity();
            entity.setId(rs.getInt("id"));
            entity.setTaskId(rs.getInt("taskId"));
            entity.setOpId(rs.getString("opId"));
            entity.setInterfaceId(rs.getString("interfaceId"));
            entity.setDataType(rs.getString("dataType"));
            entity.setField1(rs.getString("field1"));
            entity.setField2(rs.getString("field2"));
            entity.setField3(rs.getString("field3"));
            entity.setField4(rs.getString("field4"));
            entity.setField5(rs.getString("field5"));
            entity.setCreateTime(rs.getLong("createTime"));
            return entity;
        });
    }

    /**
     * 查询接口3结果数据总数
     * 
     * @param taskId 任务ID
     * @return 结果数据总数
     * @throws SQLException SQL执行异常
     */
    public long getResultCount(Integer taskId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM result_interface3 WHERE task_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}", taskId);
        return jdbcTemplate.queryForObject(sql, Long.class, taskId);
    }
}
