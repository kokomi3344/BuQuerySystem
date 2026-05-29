package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.TaskEntity;
import com.fiberhome.buquery.entity.TaskParamEntity;
import com.fiberhome.buquery.entity.TaskCommandEntity;
import com.fiberhome.buquery.entity.TaskListVO;
import com.fiberhome.buquery.common.Page;
import java.util.List;
import java.util.Map;

/**
 * 任务服务接口
 * 负责任务的创建、查询、状态管理和结果统计等操作
 */
public interface TaskService {
    /**
     * 创建任务，包含任务参数和指令
     *
     * @param task 任务实体
     * @param params 任务参数列表
     * @param commands 任务指令列表
     * @return 新创建的任务ID
     */
    Integer createTask(TaskEntity task, List<TaskParamEntity> params, List<TaskCommandEntity> commands);

    /**
     * 生成测试数据
     *
     * @param taskId 任务ID
     * @param commands 任务指令列表
     */
    void generateTestData(Integer taskId, List<TaskCommandEntity> commands);

    /**
     * 分页查询任务列表
     *
     * @param page 分页对象
     * @param appType 应用类型
     * @param status 任务状态
     * @param queryType 查询类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 任务列表VO
     */
    List<TaskListVO> getTaskList(Page page, String appType, String status, String queryType, Long startTime, Long endTime,String search);

    /**
     * 查询任务总数
     *
     * @param appType 应用类型
     * @param status 任务状态
     * @param queryType 查询类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 任务总数
     */
    long getTaskCount(String appType, String status, String queryType, Long startTime, Long endTime,String search);

    /**
     * 获取任务详情
     *
     * @param taskId 任务ID
     * @return 任务实体
     */
    TaskEntity getTaskDetail(Integer taskId);

    /**
     * 根据任务ID获取任务参数列表
     *
     * @param taskId 任务ID
     * @return 任务参数列表
     */
    List<TaskParamEntity> getParamsByTaskId(Integer taskId);

    /**
     * 分页查询任务指令列表
     *
     * @param page 分页对象
     * @param taskId 任务ID
     * @param status 指令状态
     * @return 任务指令列表
     */
    List<TaskCommandEntity> getCommandsByTaskId(Page page, Integer taskId, String status);

    /**
     * 查询任务指令总数
     *
     * @param taskId 任务ID
     * @param status 指令状态
     * @return 指令总数
     */
    long getCommandCount(Integer taskId, String status);

    /**
     * 更新任务状态
     *
     * @param taskId 任务ID
     * @param status 新状态
     */
    void updateTaskStatus(Integer taskId, String status);

    /**
     * 更新任务结果总数
     *
     * @param taskId 任务ID
     * @param resultCount 结果总数
     */
    void updateTaskResultCount(Integer taskId, Integer resultCount);

    /**
     * 更新指令状态和完成信息
     *
     * @param opId 指令ID
     * @param status 新状态
     * @param completeTime 完成时间
     * @param errorMsg 错误信息
     */
    void updateCommandStatus(Integer opId, String status, Long completeTime, String errorMsg);

    /**
     * 更新指令结果数量
     *
     * @param opId 指令ID
     * @param resultCount 结果数量
     */
    void updateCommandResultCount(Integer opId, Integer resultCount);

    /**
     * 计算任务下所有指令的结果总数
     *
     * @param taskId 任务ID
     * @return 结果总数
     */
    Integer sumResultCountByTaskId(Integer taskId);

    /**
     * 停止任务
     *
     * @param taskId 任务ID
     */
    void stopTask(Integer taskId);

    /**
     * 删除任务
     *
     * @param taskId 任务ID
     */
    void deleteTask(Integer taskId);

    /**
     * 获取任务详情及关联指令信息
     *
     * @param taskId 任务ID
     * @return 包含任务和指令信息的Map
     */
    Map<String, Object> getTaskDetailWithCommands(Integer taskId);

    /**
     * 根据任务ID和资源编码获取指令
     *
     * @param taskId 任务ID
     * @param resourceCode 资源编码
     * @return 任务指令实体
     */
    TaskCommandEntity getCommandByTaskIdAndResourceCode(Integer taskId, String resourceCode);
}
