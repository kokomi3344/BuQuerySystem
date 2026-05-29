package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.dao.TaskDao;
import com.fiberhome.buquery.dao.TaskParamDao;
import com.fiberhome.buquery.dao.TaskCommandDao;
import com.fiberhome.buquery.dao.DictionaryDao;
import com.fiberhome.buquery.dao.ResultDao;
import com.fiberhome.buquery.dao.ResourceFieldMetadataDao;
import com.fiberhome.buquery.entity.TaskEntity;
import com.fiberhome.buquery.entity.TaskParamEntity;
import com.fiberhome.buquery.entity.TaskCommandEntity;
import com.fiberhome.buquery.entity.TaskListVO;
import com.fiberhome.buquery.entity.ResourceVO;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.service.TaskService;
import com.fiberhome.buquery.service.ResourceService;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
public class TaskServiceImpl implements TaskService {

    private static final Logger logger = LoggerFactory.getLogger(TaskServiceImpl.class);
    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private TaskDao taskDao;

    @Autowired
    private TaskParamDao taskParamDao;

    @Autowired
    private TaskCommandDao taskCommandDao;

    @Autowired
    private DictionaryDao dictionaryDao;
    
    @Autowired
    private ResultDao resultDao;
    
    @Autowired
    private ResourceFieldMetadataDao resourceFieldMetadataDao;
    
    @Autowired
    private ResourceService resourceService;

    @Override
    @Transactional
    public Integer createTask(TaskEntity task, List<TaskParamEntity> params, List<TaskCommandEntity> commands) {
        try {
            if (task.getTaskName() == null || task.getTaskName().isEmpty()) {
                String queryTypeName = dictionaryDao.getDictionaryName("query_type", task.getQueryType());
                String taskName = queryTypeName + "查询_" + task.getQueryValue() + "_" + task.getCreateTime();
                task.setTaskName(taskName);
            }
            
            if (task.getXspUser() == null || task.getXspUser().isEmpty()) {
                task.setXspUser(buildDefaultXspUser());
            }
            
            Integer taskId = taskDao.createTask(task);
            
            Map<String, Integer> paramKeyToParamId = new HashMap<>();
            
            for (TaskParamEntity param : params) {
                param.setTaskId(taskId);
                Integer paramId = taskParamDao.createParam(param);
                param.setParamId(paramId);
                String paramKey = param.getResourceCode() + "_" + param.getQueryId();
                paramKeyToParamId.put(paramKey, paramId);
            }
            
            Map<String, List<Integer>> commandParamIds = new HashMap<>();
            for (TaskCommandEntity command : commands) {
                String paramKey = command.getResourceCode() + "_" + command.getQueryId();
                Integer paramId = paramKeyToParamId.get(paramKey);
                if (paramId != null) {
                    commandParamIds.computeIfAbsent(paramKey, k -> new ArrayList<>()).add(paramId);
                }
            }
            
            for (TaskCommandEntity command : commands) {
                command.setTaskId(taskId);
                String paramKey = command.getResourceCode() + "_" + command.getQueryId();
                List<Integer> paramIdList = commandParamIds.get(paramKey);
                if (paramIdList != null && !paramIdList.isEmpty()) {
                    String paramIdStr = paramIdList.stream()
                            .map(String::valueOf)
                            .collect(java.util.stream.Collectors.joining(","));
                    command.setParamId(paramIdStr);
                }
                command.setOpId(taskCommandDao.generateOpId());
                taskCommandDao.createCommand(command);
            }
            
            return taskId;
        } catch (SQLException e) {
            logger.error("创建任务失败", e);
            throw new BusinessException("创建任务失败");
        }
    }

    @Override
    public List<TaskListVO> getTaskList(Page page, String appType, String status, String queryType, Long startTime, Long endTime,String search) {
        try {
            List<TaskListVO> taskList = taskDao.getTaskListVO(page, appType, status, queryType, startTime, endTime,search);
            for (TaskListVO vo : taskList) {
                vo.setAppTypeName(dictionaryDao.getDictionaryName("app_type", vo.getAppType()));
                vo.setQueryTypeName(dictionaryDao.getDictionaryName("query_type", vo.getQueryType()));
                if (vo.getStartTime() != null) {
                    vo.setStartTimeStr(sdf.format(new Date(vo.getStartTime() * 1000)));
                }
                if (vo.getEndTime() != null) {
                    vo.setEndTimeStr(sdf.format(new Date(vo.getEndTime() * 1000)));
                }
                if (vo.getParamStartTime() != null) {
                    vo.setParamStartTimeStr(sdf.format(new Date(vo.getParamStartTime() * 1000)));
                }
                if (vo.getParamEndTime() != null) {
                    vo.setParamEndTimeStr(sdf.format(new Date(vo.getParamEndTime() * 1000)));
                }
                for (ResourceVO resource : vo.getResources()) {
                    String cmdStatus = resource.getStatus();
                    if ("success".equals(cmdStatus)) {
                        resource.setStatus("成功");
                    } else if ("failed".equals(cmdStatus)) {
                        resource.setStatus("失败");
                    } else if ("partial_success".equals(cmdStatus)) {
                        resource.setStatus("部分成功");
                    } else if ("running".equals(cmdStatus)) {
                        resource.setStatus("执行中");
                    } else if ("pending".equals(cmdStatus)) {
                        resource.setStatus("待执行");
                    } else if ("stopped".equals(cmdStatus)) {
                        resource.setStatus("已停止");
                    }
                }
                int totalCount = 0;
                int successCount = 0;
                int failCount = 0;
                for (ResourceVO resource : vo.getResources()) {
                    if (resource.getTotalCount() != null) {
                        totalCount += resource.getTotalCount();
                    }
                    if (resource.getSuccessCount() != null) {
                        successCount += resource.getSuccessCount();
                    }
                    if (resource.getFailCount() != null) {
                        failCount += resource.getFailCount();
                    }
                }
                vo.setTotalCount(totalCount);
                vo.setSuccessCount(successCount);
                vo.setFailCount(failCount);
            }
            return taskList;
        } catch (SQLException e) {
            logger.error("获取任务列表失败", e);
            throw new BusinessException("获取任务列表失败");
        }
    }

    @Override
    public long getTaskCount(String appType, String status, String queryType, Long startTime, Long endTime,String search) {
        try {
            return taskDao.getTaskCount(appType, status, queryType, startTime, endTime,search);
        } catch (SQLException e) {
            logger.error("获取任务数量失败", e);
            throw new BusinessException("获取任务数量失败");
        }
    }

    @Override
    public TaskEntity getTaskDetail(Integer taskId) {
        try {
            TaskEntity task = taskDao.getTaskById(taskId);
            task.setAppTypeName(dictionaryDao.getDictionaryName("app_type", task.getAppType()));
            task.setStatusName(dictionaryDao.getDictionaryName("task_status", task.getStatus()));
            if (task.getQueryType() != null) {
                task.setQueryTypeName(dictionaryDao.getDictionaryName("query_type", task.getQueryType()));
            }
            return task;
        } catch (SQLException e) {
            logger.error("获取任务详情失败", e);
            throw new BusinessException("获取任务详情失败");
        }
    }

    @Override
    public List<TaskParamEntity> getParamsByTaskId(Integer taskId) {
        try {
            List<TaskParamEntity> params = taskParamDao.getParamsByTaskId(taskId);
            for (TaskParamEntity param : params) {
                if (param.getQueryType() != null) {
                    param.setQueryTypeName(dictionaryDao.getDictionaryName("query_type", param.getQueryType()));
                }
            }
            return params;
        } catch (SQLException e) {
            logger.error("获取任务参数失败", e);
            throw new BusinessException("获取任务参数失败");
        }
    }

    @Override
    public List<TaskCommandEntity> getCommandsByTaskId(Page page, Integer taskId, String status) {
        try {
            List<TaskCommandEntity> commands = taskCommandDao.getCommandsByTaskId(page, taskId, status);
            for (TaskCommandEntity command : commands) {
                command.setStatusName(dictionaryDao.getDictionaryName("command_status", command.getStatus()));
            }
            return commands;
        } catch (SQLException e) {
            logger.error("获取任务指令失败", e);
            throw new BusinessException("获取任务指令失败");
        }
    }

    @Override
    public long getCommandCount(Integer taskId, String status) {
        try {
            return taskCommandDao.getCommandCount(taskId, status);
        } catch (SQLException e) {
            logger.error("获取指令数量失败", e);
            throw new BusinessException("获取指令数量失败");
        }
    }

    @Override
    public void updateTaskStatus(Integer taskId, String status) {
        try {
            taskDao.updateTaskStatus(taskId, status, null);
        } catch (SQLException e) {
            logger.error("更新任务状态失败", e);
            throw new BusinessException("更新任务状态失败");
        }
    }

    @Override
    public void updateTaskResultCount(Integer taskId, Integer resultCount) {
        try {
            taskDao.updateTaskResultCount(taskId, resultCount);
        } catch (SQLException e) {
            logger.error("更新任务结果数量失败", e);
            throw new BusinessException("更新任务结果数量失败");
        }
    }

    @Override
    public void updateCommandStatus(Integer opId, String status, Long completeTime, String errorMsg) {
        try {
            taskCommandDao.updateCommandStatus(opId, status, completeTime, errorMsg);
        } catch (SQLException e) {
            logger.error("更新指令状态失败", e);
            throw new BusinessException("更新指令状态失败");
        }
    }

    @Override
    public void updateCommandResultCount(Integer opId, Integer resultCount) {
        try {
            taskCommandDao.updateCommandResultCount(opId, resultCount);
        } catch (SQLException e) {
            logger.error("更新指令结果数量失败", e);
            throw new BusinessException("更新指令结果数量失败");
        }
    }

    @Override
    public Integer sumResultCountByTaskId(Integer taskId) {
        try {
            return taskCommandDao.sumResultCountByTaskId(taskId);
        } catch (SQLException e) {
            logger.error("获取任务结果总数失败", e);
            throw new BusinessException("获取任务结果总数失败");
        }
    }

    @Override
    public void stopTask(Integer taskId) {
        try {
            long now = System.currentTimeMillis() / 1000;
            taskDao.updateTaskStatus(taskId, "stopped", now);
            taskCommandDao.stopCommandsByTaskId(taskId, now);
        } catch (SQLException e) {
            logger.error("停止任务失败", e);
            throw new BusinessException("停止任务失败");
        }
    }

    @Override
    public void deleteTask(Integer taskId) {
        try {
            long now = System.currentTimeMillis() / 1000;
            taskDao.deleteTask(taskId, now);
            taskCommandDao.deleteCommandsByTaskId(taskId, now);
        } catch (SQLException e) {
            logger.error("删除任务失败", e);
            throw new BusinessException("删除任务失败");
        }
    }

    @Override
    public Map<String, Object> getTaskDetailWithCommands(Integer taskId) {
        try {
            TaskEntity task = getTaskDetail(taskId);
            List<TaskCommandEntity> commands = getCommandsByTaskId(null, taskId, null);
            
            Map<String, Object> result = new HashMap<>();
            result.put("task", task);
            result.put("commands", commands);
            return result;
        } catch (Exception e) {
            logger.error("获取任务详情及指令失败", e);
            throw new BusinessException("获取任务详情及指令失败");
        }
    }
    
    @Override
    @Transactional
    public void generateTestData(Integer taskId, List<TaskCommandEntity> commands) {
        try {
            logger.info("开始生成测试数据，taskId={}, commands数量={}", taskId, commands.size());
            long now = System.currentTimeMillis() / 1000;
            Random random = new Random();
            
            for (TaskCommandEntity command : commands) {
                String resourceCode = command.getResourceCode();
                Integer opId = command.getOpId();
                
                String resultTable = getResultTableFromResource(resourceCode);
                logger.info("处理资源: resourceCode={}, opId={}, resultTable={}", resourceCode, opId, resultTable);
                
                List<ResourceFieldMetadataEntity> fields = resourceFieldMetadataDao.getByResourceCode(resourceCode);
                logger.info("获取字段元数据: resourceCode={}, fields数量={}", resourceCode, fields.size());
                
                if (fields.isEmpty()) {
                    logger.info("字段元数据不存在，创建默认字段元数据: resourceCode={}", resourceCode);
                    fields = createDefaultFields(resourceCode);
                    logger.info("默认字段元数据创建完成，fields数量={}", fields.size());
                }
                
                boolean tableExists = resultDao.tableExists(resultTable);
                logger.info("检查表是否存在: resultTable={}, exists={}", resultTable, tableExists);
                
                if (!tableExists) {
                    logger.info("开始创建结果表: {}", resultTable);
                    resultDao.createResultTable(resultTable, resourceCode, fields);
                    logger.info("结果表创建成功: {}", resultTable);
                }
                
                int resultCount = 95;
                logger.info("开始插入 {} 条测试数据到表 {}", resultCount, resultTable);
                
                for (int i = 0; i < resultCount; i++) {
                    Map<String, Object> data = generateTestDataItem(fields, random, i + 1);
                    resultDao.saveResult(resultTable, resourceCode, taskId, opId, data);
                }
                
                logger.info("测试数据插入完成，共 {} 条", resultCount);
                
                taskCommandDao.updateCommandStatus(opId, "success", now, null);
                taskCommandDao.updateCommandResultCount(opId, resultCount);
                logger.info("更新command状态完成: opId={}, resultCount={}", opId, resultCount);
            }
            
            Integer totalResultCount = taskCommandDao.sumResultCountByTaskId(taskId);
            logger.info("更新任务结果总数: totalResultCount={}", totalResultCount);
            taskDao.updateTaskResultCount(taskId, totalResultCount);
            taskDao.updateTaskStatus(taskId, "completed", now);
            taskDao.updateTaskStartTime(taskId, now - 5);
            
            logger.info("测试数据生成完成");
            
        } catch (Exception e) {
            logger.error("生成测试数据失败", e);
            throw new BusinessException("生成测试数据失败: " + e.getMessage());
        }
    }
    
    private List<ResourceFieldMetadataEntity> createDefaultFields(String resourceCode) throws SQLException {
        List<ResourceFieldMetadataEntity> fields = new ArrayList<>();
        long now = System.currentTimeMillis() / 1000;
        
        Object[][] defaultFields = {
            {"phone", "手机号", "varchar", 1},
            {"name", "姓名", "varchar", 2},
            {"idcard", "身份证号", "varchar", 3},
            {"address", "地址", "varchar", 4},
            {"status", "状态", "varchar", 5},
            {"create_time", "创建时间", "bigint", 6},
            {"update_time", "更新时间", "bigint", 7},
            {"source", "来源", "varchar", 8},
            {"remark", "备注", "text", 9},
            {"score", "分数", "int", 10}
        };
        
        for (Object[] fieldInfo : defaultFields) {
            ResourceFieldMetadataEntity field = new ResourceFieldMetadataEntity();
            field.setResourceCode(resourceCode);
            field.setFieldNameEn((String) fieldInfo[0]);
            field.setFieldNameCn((String) fieldInfo[1]);
            field.setShowFieldName((String) fieldInfo[1]);
            field.setFieldType((String) fieldInfo[2]);
            field.setIsDisplay(1);
            field.setDisplayOrder((Integer) fieldInfo[3]);
            field.setCreateUser("system");
            field.setCreateTime(now);
            
            resourceFieldMetadataDao.create(field);
            fields.add(field);
            logger.info("创建字段元数据: resourceCode={}, fieldNameEn={}, fieldNameCn={}, fieldType={}", 
                resourceCode, fieldInfo[0], fieldInfo[1], fieldInfo[2]);
        }
        
        return fields;
    }
    
    private Map<String, Object> generateTestDataItem(List<ResourceFieldMetadataEntity> fields, Random random, int index) {
        Map<String, Object> data = new HashMap<>();
        long now = System.currentTimeMillis() / 1000;
        
        String[] names = {"张三", "李四", "王五", "赵六", "钱七", "孙八", "周九", "吴十", "郑一", "冯二"};
        String[] sources = {"系统导入", "手动录入", "接口同步", "批量导入", "自动采集"};
        String[] statuses = {"正常", "异常", "待处理", "已处理", "已关闭"};
        String[] addresses = {"北京市朝阳区", "上海市浦东新区", "广州市天河区", "深圳市南山区", "杭州市西湖区", 
                           "南京市鼓楼区", "成都市武侯区", "武汉市洪山区", "西安市雁塔区", "重庆市渝北区"};
        
        for (ResourceFieldMetadataEntity field : fields) {
            String fieldName = field.getFieldNameEn();
            String fieldType = field.getFieldType();
            
            if ("phone".equals(fieldName)) {
                data.put(fieldName, "1" + String.format("%010d", random.nextInt(1000000000)));
            } else if ("name".equals(fieldName)) {
                data.put(fieldName, names[random.nextInt(names.length)] + index);
            } else if ("idcard".equals(fieldName)) {
                data.put(fieldName, String.format("%06d%08d%04d", 
                    110000 + random.nextInt(1000), 
                    random.nextInt(100000000), 
                    random.nextInt(10000)));
            } else if ("address".equals(fieldName)) {
                data.put(fieldName, addresses[random.nextInt(addresses.length)] + (random.nextInt(100) + 1) + "号");
            } else if ("status".equals(fieldName)) {
                data.put(fieldName, statuses[random.nextInt(statuses.length)]);
            } else if ("source".equals(fieldName)) {
                data.put(fieldName, sources[random.nextInt(sources.length)]);
            } else if ("remark".equals(fieldName)) {
                data.put(fieldName, "测试数据备注_" + index);
            } else if ("score".equals(fieldName) || "int".equalsIgnoreCase(fieldType) || "integer".equalsIgnoreCase(fieldType)) {
                data.put(fieldName, random.nextInt(100));
            } else if ("bigint".equalsIgnoreCase(fieldType) || "long".equalsIgnoreCase(fieldType) || 
                       fieldName.contains("time")) {
                data.put(fieldName, now - random.nextInt(86400 * 30));
            } else if ("text".equalsIgnoreCase(fieldType)) {
                data.put(fieldName, "这是一段测试文本内容，编号：" + index);
            } else {
                data.put(fieldName, "测试数据_" + index);
            }
        }
        
        return data;
    }
    
    private String buildDefaultXspUser() {
        Map<String, Object> xspUser = new HashMap<>();
        xspUser.put("realname", "测试用户");
        xspUser.put("cert", "110101199001011234");
        xspUser.put("iscase", "true");
        xspUser.put("caseno", "CASE" + System.currentTimeMillis());
        xspUser.put("appid", "APP001");
        xspUser.put("appname", "测试应用");
        xspUser.put("deptcode", "DEPT001");
        xspUser.put("deptname", "测试部门");
        xspUser.put("areacode", "AREA001");
        
        try {
            return com.alibaba.fastjson.JSON.toJSONString(xspUser);
        } catch (Exception e) {
            return "{}";
        }
    }
    
    private String getResultTableFromResource(String resourceCode) {
        try {
            ResourceEntity resource = resourceService.getByResourceCode(resourceCode);
            if (resource != null && resource.getResultTable() != null && !resource.getResultTable().isEmpty()) {
                return resource.getResultTable();
            }
        } catch (Exception e) {
            logger.warn("获取资源结果表名失败: resourceCode={}", resourceCode);
        }
        return "result_" + resourceCode;
    }

    @Override
    public TaskCommandEntity getCommandByTaskIdAndResourceCode(Integer taskId, String resourceCode) {
        try {
            return taskCommandDao.getCommandByTaskIdAndResourceCode(taskId, resourceCode);
        } catch (Exception e) {
            logger.error("获取指令失败", e);
            return null;
        }
    }
}
