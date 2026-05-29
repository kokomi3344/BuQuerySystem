package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.TaskEntity;
import com.fiberhome.buquery.entity.TaskListVO;
import com.fiberhome.buquery.entity.ResourceVO;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 任务数据访问层
 * 负责task表的增删改查操作
 * 核心功能：
 * 1. 创建任务、查询任务详情
 * 2. 分页查询任务列表（带资源信息）
 * 3. 更新任务状态、开始时间、结果总数
 * 4. 逻辑删除任务
 * 5. 查询待执行的任务ID和未完成指令数量
 */
@Repository
public class TaskDao {

    private static final Logger logger = LoggerFactory.getLogger(TaskDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 任务实体行映射器，将ResultSet转换为TaskEntity */
    private final RowMapper<TaskEntity> rowMapper = (rs, rowNum) -> {
        TaskEntity entity = new TaskEntity();
        entity.setTaskId(rs.getInt("task_id"));
        entity.setAppType(rs.getString("app_type"));
        entity.setTaskName(rs.getString("task_name"));
        entity.setQueryType(rs.getString("query_type"));
        entity.setQueryValue(rs.getString("query_value"));
        entity.setStatus(rs.getString("status"));
        entity.setTotalResultCount(rs.getInt("total_result_count"));
        entity.setStartTime(rs.getObject("start_time") != null ? rs.getString("start_time") : null);
        entity.setEndTime(rs.getObject("end_time") != null ? rs.getString("end_time") : null);
        entity.setRemark(rs.getString("remark"));
        entity.setXspUser(rs.getString("xsp_user"));
        entity.setCreateUser(rs.getString("create_user"));
        entity.setCreateTime(rs.getLong("create_time"));
        entity.setUpdateUser(rs.getString("update_user"));
        entity.setUpdateTime(rs.getObject("update_time") != null ? rs.getLong("update_time") : null);
        entity.setDeleteFlag(rs.getInt("delete_flag"));
        return entity;
    };

    /**
     * 创建新任务
     * 插入任务记录到task表，返回生成的task_id
     * @param task 任务实体
     * @return 新生成的任务ID
     */
    public Integer createTask(TaskEntity task) throws SQLException {
        String sql = "INSERT INTO task (app_type, task_name, query_type, query_value, status, total_result_count, " +
                "start_time, end_time, remark, xsp_user, create_user, create_time, delete_flag) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0) RETURNING task_id";
        logger.info("SQL: {}", sql);
        logger.info("参数: appType={}, taskName={}, queryType={}, queryValue={}, status={}, createUser={}, createTime={}",
                task.getAppType(), task.getTaskName(), task.getQueryType(), task.getQueryValue(),
                task.getStatus(), task.getCreateUser(), task.getCreateTime());
        return jdbcTemplate.queryForObject(sql, Integer.class,
                task.getAppType(),
                task.getTaskName(),
                task.getQueryType(),
                task.getQueryValue(),
                task.getStatus(),
                task.getTotalResultCount() != null ? task.getTotalResultCount() : 0,
                task.getStartTime(),
                task.getEndTime(),
                task.getRemark(),
                task.getXspUser(),
                task.getCreateUser(),
                task.getCreateTime());
    }

    /**
     * 根据任务ID查询任务详情
     * 只查询未删除的记录（delete_flag=0）
     * @param taskId 任务ID
     * @return 任务实体，找不到则返回null
     */
    public TaskEntity getTaskById(Integer taskId) throws SQLException {
        String sql = "SELECT task_id, app_type, task_name, query_type, query_value, status, total_result_count, " +
                "start_time, end_time, remark, xsp_user, create_user, create_time, update_user, update_time, delete_flag " +
                "FROM task WHERE task_id = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}", taskId);
        return jdbcTemplate.queryForObject(sql, rowMapper, taskId);
    }

    /**
     * 分页查询任务列表（带资源信息）
     * 关联dictionary表获取状态名称，关联task_command和resource表获取资源信息
     * 支持按应用类型、状态、查询类型、创建时间范围筛选
     * @param page 分页参数
     * @param appType 应用类型（可选）
     * @param status 任务状态（可选）
     * @param queryType 查询类型（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 任务列表VO，包含资源信息
     */
    public List<TaskListVO> getTaskListVO(Page page, String appType, String status, String queryType, Long startTime, Long endTime, String search) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT t.task_id, t.app_type, t.task_name, t.query_type, t.query_value, t.status, " +
                "t.total_result_count, t.start_time, t.end_time, t.create_user, t.create_time, t.remark, " +
                "tp.param_start_time, tp.param_end_time, " +
                "d.name as status_name " +
                "FROM task t " +
                "LEFT JOIN dictionary d ON d.type = 'task_status' AND d.code = t.status " +
                "LEFT JOIN ( " +
                "  SELECT task_id, " +
                "         start_time as param_start_time, " +
                "         end_time as param_end_time, " +
                "         ROW_NUMBER() OVER (PARTITION BY task_id ORDER BY param_id) as rn " +
                "  FROM task_param " +
                ") tp ON t.task_id = tp.task_id AND tp.rn = 1 " +
                "WHERE t.delete_flag = 0");
        List<Object> params = new ArrayList<>();

        if (appType != null && !appType.isEmpty()) {
            sql.append(" AND t.app_type = ?");
            params.add(appType);
        }

        if (status != null && !status.isEmpty()) {
            sql.append(" AND t.status = ?");
            params.add(status);
        }
        
        if (queryType != null && !queryType.isEmpty()) {
            sql.append(" AND t.query_type = ?");
            params.add(queryType);
        }

        if (startTime != null) {
            sql.append(" AND t.create_time >= ?");
            params.add(startTime);
        }

       /* if (endTime != null) {
            sql.append(" AND t.create_time <= ?");
            params.add(endTime);
        }*/
        
        if (search != null && !search.isEmpty()) {
            sql.append(" AND (t.query_value LIKE ? OR t.query_type LIKE ?)");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }

        sql.append(" ORDER BY t.create_time DESC");

        sql.append(" LIMIT ? OFFSET ?");
        params.add(page.getPageItems());
        params.add(page.getOffset());

        logger.info("SQL: {}", sql.toString());
        logger.info("参数: {}", params);

        List<TaskListVO> taskList = jdbcTemplate.query(sql.toString(), params.toArray(), (rs, rowNum) -> {
            TaskListVO vo = new TaskListVO();
            vo.setTaskId(rs.getInt("task_id"));
            vo.setAppType(rs.getString("app_type"));
            vo.setTaskName(rs.getString("task_name"));
            vo.setQueryType(rs.getString("query_type"));
            vo.setQueryValue(rs.getString("query_value"));
            vo.setStatus(rs.getString("status"));
            vo.setStatusName(rs.getString("status_name"));
            vo.setTotalResultCount(rs.getInt("total_result_count"));
            vo.setStartTime(rs.getObject("start_time") != null ? rs.getLong("start_time") : null);
            vo.setEndTime(rs.getObject("end_time") != null ? rs.getLong("end_time") : null);
            vo.setParamStartTime(rs.getObject("param_start_time") != null ? rs.getLong("param_start_time") : null);
            vo.setParamEndTime(rs.getObject("param_end_time") != null ? rs.getLong("param_end_time") : null);
            vo.setCreateUser(rs.getString("create_user"));
            vo.setCreateTime(rs.getLong("create_time"));
            vo.setRemark(rs.getString("remark"));
            return vo;
        });

        for (TaskListVO vo : taskList) {
            fillTaskResources(vo);
        }

        return taskList;
    }

    /**
     * 填充任务的资源列表信息
     * 查询task_command表获取该任务下所有指令的资源信息
     * @param vo 任务列表VO
     */
    private void fillTaskResources(TaskListVO vo) throws SQLException {
        String sql = "SELECT tc.op_id, tc.resource_code, tc.status, tc.result_count, tc.start_time, tc.complete_time, tc.error_msg, r.resource_name " +
                "FROM task_command tc " +
                "LEFT JOIN resource r ON tc.resource_code = r.resource_code " +
                "WHERE tc.task_id = ? AND tc.delete_flag = 0 " +
                "ORDER BY tc.op_id";
        logger.info("SQL: {}", sql);
        logger.info("参数：taskId={}", vo.getTaskId());
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, vo.getTaskId());

        Map<String, ResourceVO> resourceMap = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String resourceCode = (String) row.get("resource_code");
            String status = (String) row.get("status");
            String errorMsg = (String) row.get("error_msg");
            int resultCount = row.get("result_count") != null ? ((Number) row.get("result_count")).intValue() : 0;

            if (!resourceMap.containsKey(resourceCode)) {
                ResourceVO resource = new ResourceVO();
                resource.setResourceCode(resourceCode);
                resource.setResourceName((String) row.get("resource_name"));
                resource.setTotalCount(1);
                resource.setSuccessCount("success".equals(status) ? 1 : 0);
                resource.setFailCount("failed".equals(status) ? 1 : 0);
                resource.setResultCount(resultCount);
                resource.setStartTime(row.get("start_time") != null ? ((Number) row.get("start_time")).longValue() : null);
                resource.setCompleteTime(row.get("complete_time") != null ? ((Number) row.get("complete_time")).longValue() : null);
                if ("failed".equals(status) && errorMsg != null && !errorMsg.isEmpty()) {
                    resource.setMergedErrorMsg(errorMsg);
                }
                resourceMap.put(resourceCode, resource);
            } else {
                ResourceVO existing = resourceMap.get(resourceCode);
                existing.setTotalCount(existing.getTotalCount() + 1);
                if ("success".equals(status)) {
                    existing.setSuccessCount(existing.getSuccessCount() + 1);
                } else if ("failed".equals(status)) {
                    existing.setFailCount(existing.getFailCount() + 1);
                }
                existing.setResultCount(existing.getResultCount() + resultCount);
                if ("failed".equals(status) && errorMsg != null && !errorMsg.isEmpty()) {
                    String merged = existing.getMergedErrorMsg();
                    if (merged == null || merged.isEmpty()) {
                        existing.setMergedErrorMsg(errorMsg);
                    } else if (!merged.contains(errorMsg)) {
                        existing.setMergedErrorMsg(merged + ";" + errorMsg);
                    }
                }
                if (row.get("start_time") != null) {
                    Long st = ((Number) row.get("start_time")).longValue();
                    if (existing.getStartTime() == null || st < existing.getStartTime()) {
                        existing.setStartTime(st);
                    }
                }
                if (row.get("complete_time") != null) {
                    Long ct = ((Number) row.get("complete_time")).longValue();
                    if (existing.getCompleteTime() == null || ct > existing.getCompleteTime()) {
                        existing.setCompleteTime(ct);
                    }
                }
            }
        }

        for (ResourceVO resource : resourceMap.values()) {
            int total = resource.getTotalCount();
            int success = resource.getSuccessCount();
            int fail = resource.getFailCount();
            if (success == total) {
                resource.setStatus("success");
            } else if (fail == total) {
                resource.setStatus("failed");
            } else {
                resource.setStatus("partial_success");
            }
        }

        vo.setResources(new ArrayList<>(resourceMap.values()));
    }

    /**
     * 统计符合条件的任务总数
     * 用于分页计算总页数
     * @param appType 应用类型（可选）
     * @param status 任务状态（可选）
     * @param queryType 查询类型（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 符合条件的任务总数
     */
    public long getTaskCount(String appType, String status, String queryType, Long startTime, Long endTime, String search) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM task WHERE delete_flag = 0");
        List<Object> params = new ArrayList<>();

        if (appType != null && !appType.isEmpty()) {
            sql.append(" AND app_type = ?");
            params.add(appType);
        }

        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        
        if (queryType != null && !queryType.isEmpty()) {
            sql.append(" AND query_type = ?");
            params.add(queryType);
        }

        if (startTime != null) {
            sql.append(" AND create_time >= ?");
            params.add(startTime);
        }

        /*if (endTime != null) {
            sql.append(" AND create_time <= ?");
            params.add(endTime);
        }*/
        
        if (search != null && !search.isEmpty()) {
            sql.append(" AND (query_value LIKE ? OR query_type LIKE ?)");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }

        logger.info("SQL: {}", sql.toString());
        logger.info("参数: {}", params);

        return jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Long.class);
    }

    /**
     * 更新任务状态
     * 如果提供了endTime，则同时更新结束时间
     * @param taskId 任务ID
     * @param status 新状态
     * @param endTime 结束时间（可选）
     */
    public void updateTaskStatus(Integer taskId, String status, Long endTime) throws SQLException {
        String sql;
        if (endTime != null) {
            sql = "UPDATE task SET status = ?, end_time = ?, update_time = ? WHERE task_id = ?";
            long now = System.currentTimeMillis() / 1000;
            logger.info("SQL: {}", sql);
            logger.info("参数: taskId={}, status={}, endTime={}, updateTime={}", taskId, status, endTime, now);
            jdbcTemplate.update(sql, status, endTime, now, taskId);
        } else {
            sql = "UPDATE task SET status = ?, update_time = ? WHERE task_id = ?";
            long now = System.currentTimeMillis() / 1000;
            logger.info("SQL: {}", sql);
            logger.info("参数: taskId={}, status={}, updateTime={}", taskId, status, now);
            jdbcTemplate.update(sql, status, now, taskId);
        }
    }

    /**
     * 更新任务开始时间
     * 同时将任务状态设置为running
     * @param taskId 任务ID
     * @param startTime 开始时间
     */
    public void updateTaskStartTime(Integer taskId, Long startTime) throws SQLException {
        String sql = "UPDATE task SET start_time = ?, status = 'running', update_time = ? WHERE task_id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}, startTime={}, updateTime={}", taskId, startTime, now);
        jdbcTemplate.update(sql, startTime, now, taskId);
    }

    /**
     * 更新任务结果总数
     * @param taskId 任务ID
     * @param resultCount 结果总数
     */
    public void updateTaskResultCount(Integer taskId, Integer resultCount) throws SQLException {
        String sql = "UPDATE task SET total_result_count = ?, update_time = ? WHERE task_id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}, resultCount={}, updateTime={}", taskId, resultCount, now);
        jdbcTemplate.update(sql, resultCount, now, taskId);
    }

    /**
     * 逻辑删除任务
     * 将delete_flag设置为1，不真正删除数据
     * @param taskId 任务ID
     * @param updateTime 更新时间
     */
    public void deleteTask(Integer taskId, Long updateTime) throws SQLException {
        String sql = "UPDATE task SET delete_flag = 1, update_time = ? WHERE task_id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}, updateTime={}", taskId, updateTime);
        jdbcTemplate.update(sql, updateTime, taskId);
    }

    /**
     * 查询有待执行指令的任务ID列表
     * 用于任务处理器轮询待执行的任务
     * @return 有待执行指令的任务ID列表
     */
    public List<Integer> getPendingTaskIds() throws SQLException {
        String sql = "SELECT DISTINCT tc.task_id FROM task_command tc " +
                "WHERE tc.status = 'pending' AND tc.delete_flag = 0";
        logger.info("SQL: {}", sql);
        return jdbcTemplate.queryForList(sql, Integer.class);
    }

    /**
     * 统计任务下未完成的指令数量
     * 未完成状态包括：pending（待执行）和running（执行中）
     * @param taskId 任务ID
     * @return 未完成指令数量
     */
    public long getPendingCommandCountByTaskId(Integer taskId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM task_command WHERE task_id = ? AND status IN ('pending', 'running') AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: taskId={}", taskId);
        return jdbcTemplate.queryForObject(sql, Long.class, taskId);
    }
}
