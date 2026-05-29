package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.TaskParamEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;

/**
 * 任务参数数据访问层
 * 负责task_param表的增删改查操作
 * 核心功能：
 * 1. 创建任务参数记录（一个资源一条记录）
 * 2. 根据任务ID或queryId查询参数列表
 * 3. 更新和删除参数记录
 */
@Repository
public class TaskParamDao {

    private static final Logger logger = LoggerFactory.getLogger(TaskParamDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 参数实体行映射器，将ResultSet转换为TaskParamEntity */
    private final RowMapper<TaskParamEntity> rowMapper = (rs, rowNum) -> {
        TaskParamEntity entity = new TaskParamEntity();
        entity.setParamId(rs.getInt("param_id"));
        entity.setTaskId(rs.getInt("task_id"));
        entity.setResourceCode(rs.getString("resource_code"));
        entity.setQueryId(rs.getString("query_id"));
        entity.setQueryType(rs.getString("query_type"));
        entity.setQueryValue(rs.getString("query_value"));
        entity.setStartTime(rs.getObject("start_time") != null ? rs.getLong("start_time") : null);
        entity.setEndTime(rs.getObject("end_time") != null ? rs.getLong("end_time") : null);
        entity.setCreateTime(rs.getLong("create_time"));
        return entity;
    };

    /**
     * 创建任务参数
     * 插入参数记录到task_param表，返回生成的param_id
     * @param param 参数实体
     * @return 新生成的参数ID
     */
    public Integer createParam(TaskParamEntity param) throws SQLException {
        String sql = "INSERT INTO task_param (task_id, resource_code, query_id, query_type, query_value, " +
                "start_time, end_time, create_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING param_id";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}, resourceCode={}, queryId={}, queryType={}, queryValue={}, createTime={}",
                param.getTaskId(), param.getResourceCode(), param.getQueryId(),
                param.getQueryType(), param.getQueryValue(), param.getCreateTime());
        return jdbcTemplate.queryForObject(sql, Integer.class,
                param.getTaskId(),
                param.getResourceCode(),
                param.getQueryId(),
                param.getQueryType(),
                param.getQueryValue(),
                param.getStartTime(),
                param.getEndTime(),
                param.getCreateTime());
    }

    /**
     * 根据参数ID查询参数详情
     * @param paramId 参数ID
     * @return 参数实体，找不到则返回null
     */
    public TaskParamEntity getById(Integer paramId) throws SQLException {
        String sql = "SELECT param_id, task_id, resource_code, query_id, query_type, query_value, " +
                "start_time, end_time, create_time FROM task_param WHERE param_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: paramId={}", paramId);
        return jdbcTemplate.queryForObject(sql, rowMapper, paramId);
    }

    /**
     * 根据任务ID查询所有参数
     * 用于获取任务下所有资源的查询参数
     * @param taskId 任务ID
     * @return 参数列表
     */
    public List<TaskParamEntity> getParamsByTaskId(Integer taskId) throws SQLException {
        String sql = "SELECT param_id, task_id, resource_code, query_id, query_type, query_value, " +
                "start_time, end_time, create_time FROM task_param WHERE task_id = ? ORDER BY param_id";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}", taskId);
        return jdbcTemplate.query(sql, rowMapper, taskId);
    }

    /**
     * 根据queryId查询所有参数
     * queryId是同一批次查询的唯一标识，一个queryId对应多个资源的参数
     * @param queryId 查询ID
     * @return 参数列表
     */
    public List<TaskParamEntity> getParamsByQueryId(String queryId) throws SQLException {
        String sql = "SELECT param_id, task_id, resource_code, query_id, query_type, query_value, " +
                "start_time, end_time, create_time FROM task_param WHERE query_id = ? ORDER BY param_id";
        logger.info("SQL: {}", sql);
        logger.info("参数: queryId={}", queryId);
        return jdbcTemplate.query(sql, rowMapper, queryId);
    }

    /**
     * 更新参数记录
     * @param param 参数实体
     */
    public void update(TaskParamEntity param) throws SQLException {
        String sql = "UPDATE task_param SET resource_code = ?, query_id = ?, query_type = ?, query_value = ?, " +
                "start_time = ?, end_time = ? WHERE param_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: resourceCode={}, queryId={}, queryType={}, queryValue={}, paramId={}",
                param.getResourceCode(), param.getQueryId(), param.getQueryType(),
                param.getQueryValue(), param.getParamId());
        jdbcTemplate.update(sql,
                param.getResourceCode(),
                param.getQueryId(),
                param.getQueryType(),
                param.getQueryValue(),
                param.getStartTime(),
                param.getEndTime(),
                param.getParamId());
    }

    /**
     * 删除参数记录
     * @param paramId 参数ID
     */
    public void delete(Integer paramId) throws SQLException {
        String sql = "DELETE FROM task_param WHERE param_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: paramId={}", paramId);
        jdbcTemplate.update(sql, paramId);
    }

    /**
     * 删除任务下的所有参数
     * @param taskId 任务ID
     */
    public void deleteByTaskId(Integer taskId) throws SQLException {
        String sql = "DELETE FROM task_param WHERE task_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}", taskId);
        jdbcTemplate.update(sql, taskId);
    }
}
