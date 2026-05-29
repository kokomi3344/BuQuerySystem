package com.fiberhome.buquery.app;

import com.fiberhome.buquery.dao.TaskCommandDao;
import com.fiberhome.buquery.dao.TaskDao;
import com.fiberhome.buquery.dao.ResourceFieldMetadataDao;
import com.fiberhome.buquery.dao.ResourceDao;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.entity.TaskCommandEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 结果处理器
 * 负责处理第三方接口返回的结果数据
 * 核心功能：
 * 1. 解析接口返回的JSON数据
 * 2. 提取字段元数据并更新元数据表
 * 3. 动态创建或修改结果表结构
 * 4. 将结果数据入库
 * 5. 更新任务指令状态和任务总状态
 */
@Component
public class ResultHandler {

    private static final Logger logger = LoggerFactory.getLogger(ResultHandler.class);

    @Autowired
    private TableManager tableManager;

    @Autowired
    private MetadataUpdater metadataUpdater;

    @Autowired
    private TaskDao taskDao;

    @Autowired
    private TaskCommandDao taskCommandDao;

    @Autowired
    private ResourceFieldMetadataDao metadataDao;
    
    @Autowired
    private ResourceDao resourceDao;

    /**
     * 处理接口返回的结果数据
     * 处理流程：
     * 1. 解析JSON响应数据
     * 2. 提取数据列表
     * 3. 从第一条数据中提取字段元数据
     * 4. 更新元数据表
     * 5. 检查结果表是否存在，不存在则创建，存在则检查是否需要添加新字段
     * 6. 批量插入数据到结果表
     * 7. 更新指令状态（成功/失败、结果数量）
     * 8. 检查任务下所有指令是否完成，如果完成则更新任务状态
     * @param resourceCode 资源编码
     * @param responseData 接口返回的JSON数据
     * @param taskId 任务ID
     * @param opId 指令ID
     */
    public void handleResult(String resourceCode, String responseData, Integer taskId, Integer opId) {
        try {
            logger.info("开始处理结果数据: resourceCode={}, taskId={}, opId={}", resourceCode, taskId, opId);

            String resultTable = getResultTable(resourceCode);
            logger.info("使用结果表: resourceCode={}, resultTable={}", resourceCode, resultTable);

            JSONObject responseJson = JSON.parseObject(responseData);
            
            JSONArray dataList = extractDataList(responseJson);
            if (dataList == null || dataList.isEmpty()) {
                logger.info("接口返回数据为空: resourceCode={}", resourceCode);
                updateCommandStatus(opId, "success", 0, null);
                return;
            }

            List<ResourceFieldMetadataEntity> fields = extractFields(dataList.getJSONObject(0));
            
            metadataUpdater.updateMetadata(resourceCode, fields);

            if (!tableManager.tableExists(resultTable)) {
                tableManager.createTable(resultTable, fields);
            } else {
                tableManager.alterTable(resultTable, fields);
            }

            int count = 0;
            for (int i = 0; i < dataList.size(); i++) {
                JSONObject dataItem = dataList.getJSONObject(i);
                Map<String, Object> dataMap = dataItem.getInnerMap();
                tableManager.insertData(resultTable, taskId, opId, dataMap);
                count++;
            }

            logger.info("数据入库完成: resourceCode={}, resultTable={}, count={}", resourceCode, resultTable, count);

            updateCommandStatus(opId, "success", count, null);

        } catch (Exception e) {
            logger.error("处理结果数据失败: resourceCode={}", resourceCode, e);
            updateCommandStatus(opId, "failed", 0, e.getMessage());
        }
    }
    
    /**
     * 获取资源对应的结果表名
     * 优先使用资源配置的表名，如果没有配置则使用默认格式：result_资源编码
     * @param resourceCode 资源编码
     * @return 结果表名
     */
    private String getResultTable(String resourceCode) {
        try {
            ResourceEntity resource = resourceDao.getByResourceCode(resourceCode);
            if (resource != null && resource.getResultTable() != null && !resource.getResultTable().isEmpty()) {
                return resource.getResultTable();
            }
        } catch (Exception e) {
            logger.warn("获取资源结果表名失败: resourceCode={}", resourceCode);
        }
        return "result_" + resourceCode;
    }

    /**
     * 从响应JSON中提取数据列表
     * 支持多种常见的接口响应格式：
     * - {"data": [...]}
     * - {"data": {"list": [...]}}
     * - {"data": {"records": [...]}}
     * - {"data": {"rows": [...]}}
     * - {"list": [...]}
     * - {"records": [...]}
     * - {"rows": [...]}
     * @param responseJson 响应JSON对象
     * @return 数据列表，如果找不到则返回null
     */
    private JSONArray extractDataList(JSONObject responseJson) {
        if (responseJson.containsKey("data")) {
            Object data = responseJson.get("data");
            if (data instanceof JSONArray) {
                return (JSONArray) data;
            } else if (data instanceof JSONObject) {
                JSONObject dataObj = (JSONObject) data;
                if (dataObj.containsKey("list")) {
                    return dataObj.getJSONArray("list");
                } else if (dataObj.containsKey("records")) {
                    return dataObj.getJSONArray("records");
                } else if (dataObj.containsKey("rows")) {
                    return dataObj.getJSONArray("rows");
                }
            }
        }
        
        if (responseJson.containsKey("list")) {
            return responseJson.getJSONArray("list");
        }
        
        if (responseJson.containsKey("records")) {
            return responseJson.getJSONArray("records");
        }
        
        if (responseJson.containsKey("rows")) {
            return responseJson.getJSONArray("rows");
        }
        
        return null;
    }

    /**
     * 从数据项中提取字段元数据
     * 遍历JSON对象的所有key，创建字段元数据实体
     * 根据值类型自动推断数据库字段类型
     * @param dataItem 数据项JSON对象
     * @return 字段元数据列表
     */
    private List<ResourceFieldMetadataEntity> extractFields(JSONObject dataItem) {
        List<ResourceFieldMetadataEntity> fields = new ArrayList<>();
        long now = System.currentTimeMillis() / 1000;

        for (String key : dataItem.keySet()) {
            ResourceFieldMetadataEntity field = new ResourceFieldMetadataEntity();
            field.setFieldNameEn(key);
            field.setFieldNameCn(key);
            field.setShowFieldName(key);
            field.setFieldType(detectFieldType(dataItem.get(key)));
            //field.setFieldLength(255);
            field.setIsDisplay(1);
            field.setDisplayOrder(0);
            field.setCreateTime(now);
            field.setCreateUser("system");
            field.setDeleteFlag(0);
            fields.add(field);
        }

        return fields;
    }

    /**
     * 检测字段值类型，返回对应的数据库字段类型
     * 支持类型：bigint、double、boolean、text、varchar
     * @param value 字段值
     * @return 数据库字段类型
     */
    private String detectFieldType(Object value) {
        if (value == null) {
            return "varchar";
        }
        if (value instanceof Integer || value instanceof Long) {
            return "bigint";
        }
        if (value instanceof Double || value instanceof Float) {
            return "double";
        }
        if (value instanceof Boolean) {
            return "boolean";
        }
        String str = value.toString();
        if (str.length() > 255) {
            return "text";
        }
        return "varchar";
    }

    /**
     * 更新指令状态
     * 更新指令的执行状态、结果数量、完成时间和错误信息
     * 同时检查任务下所有指令是否完成，如果完成则更新任务状态
     * @param opId 指令ID
     * @param status 状态：success成功、failed失败
     * @param resultCount 结果数量
     * @param errorMsg 错误信息
     */
    private void updateCommandStatus(Integer opId, String status, Integer resultCount, String errorMsg) {
        try {
            long now = System.currentTimeMillis() / 1000;
            
            if ("success".equals(status) || "failed".equals(status)) {
                taskCommandDao.updateCommandStatus(opId, status, now, errorMsg);
                if (resultCount != null) {
                    taskCommandDao.updateCommandResultCount(opId, resultCount);
                }
            }
            
            // 更新任务总状态
            updateTaskStatus(opId);
            
        } catch (Exception e) {
            logger.error("更新指令状态失败: opId={}", opId, e);
        }
    }

    /**
     * 更新任务总状态
     * 检查任务下所有指令是否都已完成
     * 如果都已完成，则更新任务状态为completed，并计算总结果数量
     * @param opId 指令ID，用于获取任务ID
     */
    private void updateTaskStatus(Integer opId) {
        try {
            // 通过 opId 获取 task_id
            TaskCommandEntity command = taskCommandDao.getByOpId(opId);
            if (command == null) {
                logger.error("未找到指令信息: opId={}", opId);
                return;
            }
            
            Integer taskId = command.getTaskId();
            
            // 查询该任务下是否还有未完成的指令
            long pendingCount = taskDao.getPendingCommandCountByTaskId(taskId);
            
            if (pendingCount == 0) {
                // 所有指令都已完成，更新任务状态为 completed
                long now = System.currentTimeMillis() / 1000;
                taskDao.updateTaskStatus(taskId, "completed", now);
                logger.info("任务所有指令已完成: taskId={}", taskId);
                
                // 计算并更新结果总数
                Integer totalResultCount = taskCommandDao.sumResultCountByTaskId(taskId);
                if (totalResultCount != null) {
                    taskDao.updateTaskResultCount(taskId, totalResultCount);
                    logger.info("更新任务结果总数: taskId={}, totalResultCount={}", taskId, totalResultCount);
                }
            }
            
        } catch (Exception e) {
            logger.error("更新任务状态失败: opId={}", opId, e);
        }
    }
}
