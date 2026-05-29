package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.common.ApiResult;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.entity.TaskEntity;
import com.fiberhome.buquery.entity.TaskListVO;
import com.fiberhome.buquery.entity.TaskParamEntity;
import com.fiberhome.buquery.entity.TaskCommandEntity;
import com.fiberhome.buquery.service.TaskService;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 任务控制器
 * 提供任务的创建、查询、停止和删除等操作接口
 */
@RestController
@RequestMapping("/api/task")
public class TaskController {

    private static final Logger logger = LoggerFactory.getLogger(TaskController.class);

    /** 任务服务 */
    @Autowired
    private TaskService taskService;

    /**
     * 创建任务
     * 根据请求参数创建任务，并生成任务参数和指令
     * 
     * @param params 任务参数，包含业务类型、查询值、资源编码等
     * @return 创建的任务ID和任务名称
     */
    @PostMapping("/create")
    public ApiResult createTask(@RequestBody Map<String, Object> params) {
        try {
            logger.info("创建任务请求：{}", params);
            
            TaskEntity task = new TaskEntity();
            task.setAppType(MapUtils.getString(params, "businessSecond"));
            task.setCreateUser(MapUtils.getString(params, "createUser"));
            task.setCreateTime(System.currentTimeMillis() / 1000);
            task.setStatus("pending");
            
            String timeType = MapUtils.getString(params, "timeType");
            String startTimeStr = MapUtils.getString(params, "startTime");
            String endTimeStr = MapUtils.getString(params, "endTime");
            
            Long[] timeRange = calculateTimeRange(timeType, startTimeStr, endTimeStr);
            Long startTime = timeRange[0];
            Long endTime = timeRange[1];
            
            List<TaskParamEntity> paramList = new ArrayList<>();
            List<TaskCommandEntity> commandList = new ArrayList<>();
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> paramsList = (List<Map<String, Object>>) params.get("params");
            
            if (paramsList != null && !paramsList.isEmpty()) {
                int queryIdCounter = 1;
                for (Map<String, Object> paramGroup : paramsList) {
                    String queryType = MapUtils.getString(paramGroup, "queryType");
                    String queryValue = MapUtils.getString(paramGroup, "queryValue");
                    @SuppressWarnings("unchecked")
                    List<String> resourceCodes = (List<String>) paramGroup.get("resourceCodes");
                    
                    if (queryIdCounter == 1) {
                        task.setQueryType(queryType);
                        task.setQueryValue(queryValue);
                    }
                    
                    String queryId = String.valueOf(queryIdCounter);
                    
                    if (resourceCodes != null) {
                        for (String resourceCode : resourceCodes) {
                            TaskParamEntity param = new TaskParamEntity();
                            param.setResourceCode(resourceCode);
                            param.setQueryId(queryId);
                            param.setQueryType(queryType);
                            param.setQueryValue(queryValue);
                            param.setStartTime(startTime);
                            param.setEndTime(endTime);
                            param.setCreateTime(task.getCreateTime());
                            paramList.add(param);
                            
                            TaskCommandEntity command = new TaskCommandEntity();
                            command.setResourceCode(resourceCode);
                            command.setQueryId(queryId);
                            command.setStatus("pending");
                            command.setDispatchTime(task.getCreateTime());
                            command.setCreateUser(task.getCreateUser());
                            command.setCreateTime(task.getCreateTime());
                            commandList.add(command);
                        }
                    }
                    queryIdCounter++;
                }
            } else {
                String queryType = MapUtils.getString(params, "businessThird");
                String queryValue = MapUtils.getString(params, "queryValue");
                @SuppressWarnings("unchecked")
                List<String> resourceCodes = (List<String>) params.get("resourceCodes");
                
                task.setQueryType(queryType);
                task.setQueryValue(queryValue);
                
                String queryId = "1";
                
                if (resourceCodes != null) {
                    for (String resourceCode : resourceCodes) {
                        TaskParamEntity param = new TaskParamEntity();
                        param.setResourceCode(resourceCode);
                        param.setQueryId(queryId);
                        param.setQueryType(queryType);
                        param.setQueryValue(queryValue);
                        param.setStartTime(startTime);
                        param.setEndTime(endTime);
                        param.setCreateTime(task.getCreateTime());
                        paramList.add(param);
                        
                        TaskCommandEntity command = new TaskCommandEntity();
                        command.setResourceCode(resourceCode);
                        command.setQueryId(queryId);
                        command.setStatus("pending");
                        command.setDispatchTime(task.getCreateTime());
                        command.setCreateUser(task.getCreateUser());
                        command.setCreateTime(task.getCreateTime());
                        commandList.add(command);
                    }
                }
            }
            
            Integer taskId = taskService.createTask(task, paramList, commandList);
            
            try {
                taskService.generateTestData(taskId, commandList);
            } catch (Exception e) {
                logger.warn("生成测试数据失败，不影响任务创建：{}", e.getMessage());
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("taskId", taskId);
            result.put("taskName", task.getTaskName());
            return ApiResult.ok(result);
        } catch (BusinessException e) {
            logger.error("创建任务业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("创建任务系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 分页查询任务列表
     * 
     * @param pageNo 页码
     * @param pageItems 每页条数
     * @param appType 应用类型
     * @param status 任务状态
     * @param queryType 查询类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 任务列表和分页信息
     */
    @GetMapping("/list")
    public ApiResult getTaskList(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageItems,
            @RequestParam(required = false) String appType,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String queryType,
            @RequestParam(required = false) Long startTime,
            @RequestParam(required = false) Long endTime,
            @RequestParam(required = false) String search) {
        try {
            logger.info("查询任务列表，pageNo={}, pageItems={}, appType={}, status={}, queryType={}", pageNo, pageItems, appType, status, queryType, search);
            Page page = new Page(pageNo, pageItems);
            long totalRows = taskService.getTaskCount(appType, status, queryType, startTime, endTime,search);
            page.setTotalRows(totalRows);
            List<TaskListVO> list = taskService.getTaskList(page, appType, status, queryType, startTime, endTime,search);
            Map<String, Object> result = new HashMap<>();
            result.put("list", list);
            result.put("page", page);
            return ApiResult.ok(result);
        } catch (BusinessException e) {
            logger.error("查询任务列表业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询任务列表系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 获取任务详情（包含指令信息）
     * 
     * @param taskId 任务ID
     * @return 任务详情
     */
    @GetMapping("/detail")
    public ApiResult getTaskDetail(@RequestParam Integer taskId) {
        try {
            logger.info("查询任务详情，taskId={}", taskId);
            Map<String, Object> result = taskService.getTaskDetailWithCommands(taskId);
            return ApiResult.ok(result);
        } catch (BusinessException e) {
            logger.error("查询任务详情业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询任务详情系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 停止任务
     * 
     * @param params 包含任务ID的参数
     * @return 操作结果
     */
    @PostMapping("/stop")
    public ApiResult stopTask(@RequestBody Map<String, Object> params) {
        try {
            Integer taskId = MapUtils.getInteger(params, "taskId");
            logger.info("停止任务请求，taskId={}", taskId);
            taskService.stopTask(taskId);
            return ApiResult.ok();
        } catch (BusinessException e) {
            logger.error("停止任务业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("停止任务系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 删除任务
     * 
     * @param params 包含任务ID的参数
     * @return 操作结果
     */
    @PostMapping("/delete")
    public ApiResult deleteTask(@RequestBody Map<String, Object> params) {
        try {
            Integer taskId = MapUtils.getInteger(params, "taskId");
            logger.info("删除任务请求，taskId={}", taskId);
            taskService.deleteTask(taskId);
            return ApiResult.ok();
        } catch (BusinessException e) {
            logger.error("删除任务业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("删除任务系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }
    
    /**
     * 批量停止任务
     * 
     * @param params 包含任务ID列表的参数
     * @return 操作结果
     */
    @PostMapping("/batchStop")
    public ApiResult batchStopTasks(@RequestBody Map<String, Object> params) {
        try {
            @SuppressWarnings("unchecked")
            List<Integer> taskIds = (List<Integer>) params.get("taskIds");
            logger.info("批量停止任务请求，taskIds={}", taskIds);
            if (taskIds != null && !taskIds.isEmpty()) {
                for (Integer taskId : taskIds) {
                    taskService.stopTask(taskId);
                }
            }
            return ApiResult.ok();
        } catch (BusinessException e) {
            logger.error("批量停止任务业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("批量停止任务系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }
    
    /**
     * 批量删除任务
     * 
     * @param params 包含任务ID列表的参数
     * @return 操作结果
     */
    @PostMapping("/batchDelete")
    public ApiResult batchDeleteTasks(@RequestBody Map<String, Object> params) {
        try {
            List<Integer> taskIds = (List<Integer>) params.get("taskIds");
            logger.info("批量删除任务请求，taskIds={}", taskIds);
            if (taskIds != null && !taskIds.isEmpty()) {
                for (Integer taskId : taskIds) {
                    taskService.deleteTask(taskId);
                }
            }
            return ApiResult.ok();
        } catch (BusinessException e) {
            logger.error("批量删除任务业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("批量删除任务系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }
    
    /**
     * 解析时间字符串为时间戳
     * 
     * @param timeStr 时间字符串，格式为yyyy-MM-dd HH:mm:ss
     * @return 时间戳（秒）
     */
    private Long parseTimeToTimestamp(String timeStr) {
        if (timeStr == null || timeStr.isEmpty()) {
            return null;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.parse(timeStr).getTime() / 1000;
        } catch (ParseException e) {
            logger.warn("时间格式解析失败: {}", timeStr);
            return null;
        }
    }
    
    /**
     * 计算时间范围
     * 根据时间类型计算开始和结束时间
     * 
     * @param timeType 时间类型（24h、48h、week、month等）
     * @param startTimeStr 自定义开始时间
     * @param endTimeStr 自定义结束时间
     * @return 时间范围数组，[0]为开始时间，[1]为结束时间
     */
    private Long[] calculateTimeRange(String timeType, String startTimeStr, String endTimeStr) {
        Long endTime = System.currentTimeMillis() / 1000;
        Long startTime = null;
        
        if ("custom".equals(timeType)) {
            startTime = parseTimeToTimestamp(startTimeStr);
            endTime = parseTimeToTimestamp(endTimeStr);
            if (endTime == null) {
                endTime = System.currentTimeMillis() / 1000;
            }
        } else if (timeType != null && !timeType.isEmpty()) {
            Map<String, Long> timeMap = new HashMap<>();
            timeMap.put("24h", 24 * 60 * 60L);
            timeMap.put("48h", 48 * 60 * 60L);
            timeMap.put("week", 7 * 24 * 60 * 60L);
            timeMap.put("month", 30L * 24 * 60 * 60);
            timeMap.put("3month", 90L * 24 * 60 * 60);
            timeMap.put("6month", 180L * 24 * 60 * 60);
            timeMap.put("year", 365L * 24 * 60 * 60);
            
            Long offset = timeMap.get(timeType);
            if (offset != null) {
                startTime = endTime - offset;
            }
        }
        
        return new Long[]{startTime, endTime};
    }
}
