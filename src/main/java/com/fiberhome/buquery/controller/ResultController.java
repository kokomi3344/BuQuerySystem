package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.common.ApiResult;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.service.ResultService;
import com.fiberhome.buquery.service.ResourceFieldMetadataService;
import com.fiberhome.buquery.service.TaskService;
import com.fiberhome.buquery.service.ResourceService;
import com.fiberhome.buquery.util.DataConvertUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 结果控制器
 * 提供任务结果数据的查询和展示接口
 */
@RestController
@RequestMapping("/api/result")
public class ResultController {

    private static final Logger logger = LoggerFactory.getLogger(ResultController.class);

    /** 结果服务 */
    @Autowired
    private ResultService resultService;

    /** 资源字段元数据服务 */
    @Autowired
    private ResourceFieldMetadataService metadataService;

    /** 任务服务 */
    @Autowired
    private TaskService taskService;
    
    /** 资源服务 */
    @Autowired
    private ResourceService resourceService;

    /**
     * 获取结果概览信息
     * 
     * @param taskId 任务ID
     * @return 结果概览
     */
    @GetMapping("/overview")
    public ApiResult getResultOverview(@RequestParam Integer taskId) {
        try {
            logger.info("查询结果概览，taskId={}", taskId);
            return ApiResult.ok();
        } catch (BusinessException e) {
            logger.error("查询结果概览业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询结果概览系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }

    /**
     * 分页查询结果数据
     * 根据任务ID和资源编码获取结果数据，应用字段格式化函数
     * 
     * @param pageNo 页码
     * @param pageItems 每页条数
     * @param taskId 任务ID
     * @param resourceCode 资源编码
     * @return 结果数据、字段信息和分页信息
     */
    @GetMapping("/data")
    public ApiResult getResultData(
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageItems,
            @RequestParam Integer taskId,
            @RequestParam String resourceCode) {
        try {
            logger.info("查询结果数据，taskId={}, resourceCode={}, pageNo={}, pageItems={}", 
                    taskId, resourceCode, pageNo, pageItems);
            
            Page page = new Page(pageNo, pageItems);
            Map<String, Object> result = new HashMap<>();

            String resultTable = getResultTable(resourceCode);
            if (resultTable == null || resultTable.isEmpty()) {
                result.put("fields", java.util.Collections.emptyList());
                result.put("list", java.util.Collections.emptyList());
                result.put("total", 0);
                result.put("page", page);
                return ApiResult.ok(result);
            }

            boolean tableExists = resultService.resultTableExists(resultTable);
            if (!tableExists) {
                result.put("fields", java.util.Collections.emptyList());
                result.put("list", java.util.Collections.emptyList());
                result.put("total", 0);
                result.put("page", page);
                return ApiResult.ok(result);
            }

            List<ResourceFieldMetadataEntity> fields = metadataService.getDisplayMetadataByResourceCode(resourceCode);
            result.put("fields", fields);
            result.put("resourceCode", resourceCode);
            result.put("resultTable", resultTable);

            long totalRows = resultService.getResultCount(resultTable, taskId);
            page.setTotalRows(totalRows);
            result.put("total", totalRows);
            result.put("page", page);

            List<Map<String, Object>> list = resultService.getResultList(resultTable, resourceCode, taskId, page);
            
            list = applyFieldFormatFunction(list, fields);
            
            result.put("list", list);

            return ApiResult.ok(result);
        } catch (BusinessException e) {
            logger.error("查询结果数据业务异常：{}", e.getMessage());
            return ApiResult.error(e.getMessage());
        } catch (Exception e) {
            logger.error("查询结果数据系统异常：", e);
            return ApiResult.error("系统错误");
        }
    }
    
    /**
     * 获取资源对应的结果表名
     * 优先使用资源表中配置的表名，否则使用默认命名规则
     * 
     * @param resourceCode 资源编码
     * @return 结果表名
     */
    private String getResultTable(String resourceCode) {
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

    /**
     * 应用字段格式化函数
     * 根据字段元数据中配置的格式化函数对数据进行转换
     * 
     * @param dataList 数据列表
     * @param fields 字段元数据列表
     * @return 格式化后的数据列表
     */
    private List<Map<String, Object>> applyFieldFormatFunction(List<Map<String, Object>> dataList, List<ResourceFieldMetadataEntity> fields) {
        if (dataList == null || fields == null) {
            return dataList;
        }
        
        for (Map<String, Object> data : dataList) {
            for (ResourceFieldMetadataEntity field : fields) {
                String fieldNameEn = field.getFieldNameEn();
                String formatFunction = field.getFieldFormatFunction();
                String fieldFormat = field.getFieldFormat();
                
                if (formatFunction == null || formatFunction.isEmpty()) {
                    continue;
                }
                
                Object value = data.get(fieldNameEn);
                if (value == null) {
                    value = data.get(fieldNameEn.toLowerCase());
                }
                if (value == null) {
                    value = data.get(fieldNameEn.toUpperCase());
                }
                
                if (value == null) {
                    continue;
                }
                
                String strValue = value.toString();
                
                String convertedValue;
                if (fieldFormat != null && !fieldFormat.isEmpty()) {
                    convertedValue = DataConvertUtil.invokeMethod(formatFunction, strValue, fieldFormat);
                } else {
                    convertedValue = DataConvertUtil.invokeMethod(formatFunction, strValue);
                }
                
                data.put(fieldNameEn, convertedValue);
            }
        }
        
        return dataList;
    }
}
