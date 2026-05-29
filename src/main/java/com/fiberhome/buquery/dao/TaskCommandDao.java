package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.TaskCommandEntity;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务指令数据访问层
 * 负责task_command表的增删改查操作
 * 核心功能：
 * 1. 创建任务指令、查询指令详情
 * 2. 分页查询指令列表（关联resource表获取资源名称和结果表名）
 * 3. 更新指令状态、开始时间、结果数量
 * 4. 按任务批量停止、删除指令
 * 5. 查询待执行的指令列表（用于任务处理器轮询）
 */
@Repository
public class TaskCommandDao {

    private static final Logger logger = LoggerFactory.getLogger(TaskCommandDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 指令实体行映射器，将ResultSet转换为TaskCommandEntity */
    private final RowMapper<TaskCommandEntity> rowMapper = (rs, rowNum) -> {
        TaskCommandEntity entity = new TaskCommandEntity();
        entity.setOpId(rs.getInt("op_id"));
        entity.setTaskId(rs.getInt("task_id"));
        entity.setParamId(rs.getString("param_id"));
        entity.setQueryId(rs.getString("query_id"));
        entity.setResourceCode(rs.getString("resource_code"));
        entity.setRequestParam(rs.getString("request_param"));
        entity.setStatus(rs.getString("status"));
        entity.setResultCount(rs.getInt("result_count"));
        entity.setDispatchTime(rs.getObject("dispatch_time") != null ? rs.getLong("dispatch_time") : null);
        entity.setStartTime(rs.getObject("start_time") != null ? rs.getLong("start_time") : null);
        entity.setCompleteTime(rs.getObject("complete_time") != null ? rs.getLong("complete_time") : null);
        entity.setErrorMsg(rs.getString("error_msg"));
        entity.setRemark(rs.getString("remark"));
        entity.setCreateUser(rs.getString("create_user"));
        entity.setCreateTime(rs.getLong("create_time"));
        entity.setUpdateUser(rs.getString("update_user"));
        entity.setUpdateTime(rs.getObject("update_time") != null ? rs.getLong("update_time") : null);
        entity.setDeleteFlag(rs.getInt("delete_flag"));
        entity.setResourceName(rs.getString("resource_name"));
        entity.setResultTable(rs.getString("result_table"));
        return entity;
    };

    /**
     * 生成新的指令ID
     * 使用MAX(op_id)+1的方式生成唯一ID，初始值为2026999
     * @return 新的指令ID
     */
    public Integer generateOpId() {
        String sql = "SELECT COALESCE(MAX(op_id), 2026998) + 1 FROM task_command";
        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    /**
     * 创建新指令
     * 插入指令记录到task_command表，返回生成的op_id
     * @param command 指令实体
     * @return 新生成的指令ID
     */
    public Integer createCommand(TaskCommandEntity command) throws SQLException {
        String sql = "INSERT INTO task_command (op_id, task_id, param_id, query_id, resource_code, request_param, " +
                "status, result_count, dispatch_time, start_time, complete_time, error_msg, remark, " +
                "create_user, create_time, delete_flag) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0) RETURNING op_id";
        logger.info("SQL: {}", sql);
        logger.info("参数: opId={}, taskId={}, paramId={}, queryId={}, resourceCode={}, status={}, createUser={}, createTime={}",
                command.getOpId(), command.getTaskId(), command.getParamId(), command.getQueryId(),
                command.getResourceCode(), command.getStatus(), command.getCreateUser(), command.getCreateTime());
        return jdbcTemplate.queryForObject(sql, Integer.class,
                command.getOpId(),
                command.getTaskId(),
                command.getParamId(),
                command.getQueryId(),
                command.getResourceCode(),
                command.getRequestParam(),
                command.getStatus(),
                command.getResultCount() != null ? command.getResultCount() : 0,
                command.getDispatchTime(),
                command.getStartTime(),
                command.getCompleteTime(),
                command.getErrorMsg(),
                command.getRemark(),
                command.getCreateUser(),
                command.getCreateTime());
    }

    /**
     * 根据指令ID查询指令详情
     * 关联resource表获取资源名称和结果表名
     * @param opId 指令ID
     * @return 指令实体，找不到则返回null
     */
    public TaskCommandEntity getByOpId(Integer opId) throws SQLException {
        String sql = "SELECT tc.op_id, tc.task_id, tc.param_id, tc.query_id, tc.resource_code, tc.request_param, " +
                "tc.status, tc.result_count, tc.dispatch_time, tc.start_time, tc.complete_time, " +
                "tc.error_msg, tc.remark, tc.create_user, tc.create_time, tc.update_user, tc.update_time, " +
                "tc.delete_flag, r.resource_name, r.result_table " +
                "FROM task_command tc " +
                "LEFT JOIN resource r ON tc.resource_code = r.resource_code " +
                "WHERE tc.op_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: opId={}", opId);
        return jdbcTemplate.queryForObject(sql, rowMapper, opId);
    }

    /**
     * 分页查询任务下的指令列表
     * 关联resource表获取资源名称和结果表名
     * 支持按状态筛选
     * @param page 分页参数（可选，为null则不分页）
     * @param taskId 任务ID
     * @param status 指令状态（可选）
     * @return 指令列表
     */
    public List<TaskCommandEntity> getCommandsByTaskId(Page page, Integer taskId, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT tc.op_id, tc.task_id, tc.param_id, tc.query_id, tc.resource_code, tc.request_param, " +
                "tc.status, tc.result_count, tc.dispatch_time, tc.start_time, tc.complete_time, " +
                "tc.error_msg, tc.remark, tc.create_user, tc.create_time, tc.update_user, tc.update_time, " +
                "tc.delete_flag, r.resource_name, r.result_table " +
                "FROM task_command tc " +
                "LEFT JOIN resource r ON tc.resource_code = r.resource_code " +
                "WHERE tc.task_id = ? AND tc.delete_flag = 0");
        List<Object> params = new ArrayList<>();
        params.add(taskId);

        if (status != null && !status.isEmpty()) {
            sql.append(" AND tc.status = ?");
            params.add(status);
        }

        sql.append(" ORDER BY r.sort_order");

        if (page != null) {
            sql.append(" LIMIT ? OFFSET ?");
            params.add(page.getPageItems());
            params.add(page.getOffset());
        }

        logger.info("SQL: {}", sql.toString());
        logger.info("参数: {}", params);

        return jdbcTemplate.query(sql.toString(), params.toArray(), rowMapper);
    }

    /**
     * 统计任务下的指令总数
     * @param taskId 任务ID
     * @param status 指令状态（可选）
     * @return 符合条件的指令总数
     */
    public long getCommandCount(Integer taskId, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM task_command WHERE task_id = ? AND delete_flag = 0");
        List<Object> params = new ArrayList<>();
        params.add(taskId);

        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        logger.info("SQL: {}", sql.toString());
        logger.info("参数: {}", params);

        return jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Long.class);
    }

    /**
     * 更新指令状态
     * 同时更新完成时间和错误信息
     * @param opId 指令ID
     * @param status 新状态
     * @param completeTime 完成时间
     * @param errorMsg 错误信息（可选）
     */
    public void updateCommandStatus(Integer opId, String status, Long completeTime, String errorMsg) throws SQLException {
        String sql = "UPDATE task_command SET status = ?, complete_time = ?, error_msg = ?, update_time = ? WHERE op_id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: opId={}, status={}, completeTime={}, errorMsg={}", opId, status, completeTime, errorMsg);
        jdbcTemplate.update(sql, status, completeTime, errorMsg, now, opId);
    }

    /**
     * 更新指令开始时间
     * 同时将指令状态设置为running
     * @param opId 指令ID
     * @param startTime 开始时间
     */
    public void updateCommandStartTime(Integer opId, Long startTime) throws SQLException {
        String sql = "UPDATE task_command SET start_time = ?, status = 'running', update_time = ? WHERE op_id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: opId={}, startTime={}", opId, startTime);
        jdbcTemplate.update(sql, startTime, now, opId);
    }

    /**
     * 更新指令结果数量
     * @param opId 指令ID
     * @param resultCount 结果数量
     */
    public void updateCommandResultCount(Integer opId, Integer resultCount) throws SQLException {
        String sql = "UPDATE task_command SET result_count = ?, update_time = ? WHERE op_id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: opId={}, resultCount={}", opId, resultCount);
        jdbcTemplate.update(sql, resultCount, now, opId);
    }

    /**
     * 统计任务下所有指令的结果总数
     * 用于更新任务的总结果数
     * @param taskId 任务ID
     * @return 结果总数
     */
    public Integer sumResultCountByTaskId(Integer taskId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(result_count), 0) FROM task_command WHERE task_id = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}", taskId);
        return jdbcTemplate.queryForObject(sql, Integer.class, taskId);
    }

    /**
     * 停止任务下所有未完成的指令
     * 将pending和running状态的指令设置为stopped，并记录错误信息
     * @param taskId 任务ID
     * @param updateTime 更新时间
     */
    public void stopCommandsByTaskId(Integer taskId, Long updateTime) throws SQLException {
        String sql = "UPDATE task_command SET status = 'stopped', error_msg = '手动停止任务', update_time = ? " +
                "WHERE task_id = ? AND status IN ('pending', 'running') AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}, updateTime={}", taskId, updateTime);
        jdbcTemplate.update(sql, updateTime, taskId);
    }

    /**
     * 逻辑删除任务下的所有指令
     * 将delete_flag设置为1，不真正删除数据
     * @param taskId 任务ID
     * @param updateTime 更新时间
     */
    public void deleteCommandsByTaskId(Integer taskId, Long updateTime) throws SQLException {
        String sql = "UPDATE task_command SET delete_flag = 1, update_time = ? WHERE task_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}, updateTime={}", taskId, updateTime);
        jdbcTemplate.update(sql, updateTime, taskId);
    }

    /**
     * 查询待执行的指令列表
     * 用于任务处理器轮询待执行的指令，每次最多查询10条
     * @return 待执行的指令列表
     */
    public List<TaskCommandEntity> getPendingCommands() throws SQLException {
        String sql = "SELECT tc.op_id, tc.task_id, tc.param_id, tc.query_id, tc.resource_code, tc.request_param, " +
                "tc.status, tc.result_count, tc.dispatch_time, tc.start_time, tc.complete_time, " +
                "tc.error_msg, tc.remark, tc.create_user, tc.create_time, tc.update_user, tc.update_time, " +
                "tc.delete_flag, r.resource_name, r.result_table " +
                "FROM task_command tc " +
                "LEFT JOIN resource r ON tc.resource_code = r.resource_code " +
                "WHERE tc.status = 'pending' AND tc.delete_flag = 0 " +
                "ORDER BY tc.op_id LIMIT 10";
        logger.info("SQL: {}", sql);
        return jdbcTemplate.query(sql, rowMapper);
    }

    /**
     * 根据任务ID和资源编码查询指令
     * 用于检查某个任务下某个资源的指令是否存在
     * @param taskId 任务ID
     * @param resourceCode 资源编码
     * @return 指令实体，找不到则返回null
     */
    public TaskCommandEntity getCommandByTaskIdAndResourceCode(Integer taskId, String resourceCode) throws SQLException {
        String sql = "SELECT tc.op_id, tc.task_id, tc.param_id, tc.query_id, tc.resource_code, tc.request_param, " +
                "tc.status, tc.result_count, tc.dispatch_time, tc.start_time, tc.complete_time, " +
                "tc.error_msg, tc.remark, tc.create_user, tc.create_time, tc.update_user, tc.update_time, " +
                "tc.delete_flag, r.resource_name, r.result_table " +
                "FROM task_command tc " +
                "LEFT JOIN resource r ON tc.resource_code = r.resource_code " +
                "WHERE tc.task_id = ? AND tc.resource_code = ? AND tc.delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}, resourceCode={}", taskId, resourceCode);
        List<TaskCommandEntity> list = jdbcTemplate.query(sql, rowMapper, taskId, resourceCode);
        return list.isEmpty() ? null : list.get(0);
    }
}
