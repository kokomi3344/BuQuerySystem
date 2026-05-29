package com.fiberhome.buquery.controller;

import com.fiberhome.buquery.dao.TaskCommandDao;
import com.fiberhome.buquery.entity.TaskCommandEntity;
import com.fiberhome.buquery.entity.TaskEntity;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.service.TaskService;
import com.fiberhome.buquery.service.ResourceFieldMetadataService;
import com.fiberhome.buquery.service.ResultService;
import com.fiberhome.buquery.service.ResourceService;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.util.DataConvertUtil;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 导出控制器
 * 提供任务结果数据导出为Excel文件的功能
 */
@RestController
@RequestMapping("/api/export")
public class ExportController {

    private static final Logger logger = LoggerFactory.getLogger(ExportController.class);

    /** 任务服务 */
    @Autowired
    private TaskService taskService;

    /** 任务指令DAO */
    @Autowired
    private TaskCommandDao taskCommandDao;

    /** 资源字段元数据服务 */
    @Autowired
    private ResourceFieldMetadataService metadataService;

    /** 结果服务 */
    @Autowired
    private ResultService resultService;
    
    /** 资源服务 */
    @Autowired
    private ResourceService resourceService;

    /**
     * 导出任务结果为Excel文件
     * 根据任务ID获取所有指令的结果数据，按资源分Sheet导出
     * 
     * @param taskId 任务ID
     * @param response HTTP响应对象
     */
    @GetMapping("/excel")
    public void exportExcel(@RequestParam Integer taskId, HttpServletResponse response) {
        try {
            logger.info("导出任务结果Excel，taskId={}", taskId);
            
            TaskEntity task = taskService.getTaskDetail(taskId);
            if (task == null) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":500,\"message\":\"任务不存在\"}");
                return;
            }

            List<TaskCommandEntity> commands = taskService.getCommandsByTaskId(null, taskId, null);
            if (commands == null || commands.isEmpty()) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":500,\"message\":\"任务没有结果数据\"}");
                return;
            }

            Workbook workbook = new XSSFWorkbook();
            
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            CellStyle dataStyle = workbook.createCellStyle();
            dataStyle.setAlignment(HorizontalAlignment.CENTER);

            for (TaskCommandEntity cmd : commands) {
                String resourceCode = cmd.getResourceCode();
                String resourceName = cmd.getResourceName();
                if (resourceName == null || resourceName.isEmpty()) {
                    resourceName = resourceCode;
                }

                String resultTable = getResultTable(resourceCode);
                if (resultTable == null || resultTable.isEmpty()) {
                    continue;
                }

                boolean tableExists = resultService.resultTableExists(resultTable);
                if (!tableExists) {
                    continue;
                }

                List<ResourceFieldMetadataEntity> fields = metadataService.getDisplayMetadataByResourceCode(resourceCode);
                List<Map<String, Object>> dataList = resultService.getAllResultList(resultTable, resourceCode, taskId);
                
                dataList = applyFieldFormatFunction(dataList, fields);

                String sheetName = resourceName;
                if (sheetName.length() > 31) {
                    sheetName = sheetName.substring(0, 31);
                }
                Sheet sheet = workbook.createSheet(sheetName);

                Row headerRow = sheet.createRow(0);
                int colIndex = 0;
                for (ResourceFieldMetadataEntity field : fields) {
                    Cell cell = headerRow.createCell(colIndex++);
                    String headerName = field.getShowFieldName();
                    if (headerName == null || headerName.isEmpty()) {
                        headerName = field.getFieldNameCn();
                    }
                    cell.setCellValue(headerName != null ? headerName : field.getFieldNameEn());
                    cell.setCellStyle(headerStyle);
                }

                for (int i = 0; i < dataList.size(); i++) {
                    Row dataRow = sheet.createRow(i + 1);
                    colIndex = 0;
                    Map<String, Object> data = dataList.get(i);
                    for (ResourceFieldMetadataEntity field : fields) {
                        Cell cell = dataRow.createCell(colIndex++);
                        String fieldName = field.getFieldNameEn();
                        Object value = data.get(fieldName);
                        if (value == null) {
                            value = data.get(fieldName.toLowerCase());
                        }
                        if (value == null) {
                            value = data.get(fieldName.toUpperCase());
                        }
                        setCellValue(cell, value, field.getFieldType());
                        cell.setCellStyle(dataStyle);
                    }
                }

                for (int i = 0; i < fields.size(); i++) {
                    sheet.autoSizeColumn(i);
                }
            }

            String queryTypeName = task.getQueryTypeName() != null ? task.getQueryTypeName() : "查询";
            String queryValue = task.getQueryValue() != null ? task.getQueryValue() : "";
            queryValue = queryValue.replaceAll("[\\\\/:*?\"<>|]", "_");
            if (queryValue.length() > 20) {
                queryValue = queryValue.substring(0, 20);
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
            String timeStr = sdf.format(new Date(task.getCreateTime() * 1000));
            
            String fileName = queryTypeName + "_" + queryValue + "_" + timeStr + "_结果.xlsx";
            fileName = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");

            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=\"" + fileName + "\"");
            response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");

            workbook.write(response.getOutputStream());
            workbook.close();
            
            logger.info("导出Excel成功，taskId={}", taskId);
        } catch (Exception e) {
            logger.error("导出Excel失败", e);
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":500,\"message\":\"导出失败\"}");
            } catch (IOException ex) {
                logger.error("写入错误响应失败", ex);
            }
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
     * 设置单元格值
     * 根据字段类型将值转换为对应的Excel单元格类型
     * 
     * @param cell 单元格对象
     * @param value 值
     * @param fieldType 字段类型
     */
    private void setCellValue(Cell cell, Object value, String fieldType) {
        if (value == null) {
            cell.setCellValue("");
            return;
        }

        String strValue = value.toString();
        
        if ("int".equalsIgnoreCase(fieldType) || "integer".equalsIgnoreCase(fieldType)) {
            try {
                cell.setCellValue(Integer.parseInt(strValue));
            } catch (NumberFormatException e) {
                cell.setCellValue(strValue);
            }
        } else if ("bigint".equalsIgnoreCase(fieldType) || "long".equalsIgnoreCase(fieldType)) {
            try {
                cell.setCellValue(Long.parseLong(strValue));
            } catch (NumberFormatException e) {
                cell.setCellValue(strValue);
            }
        } else {
            cell.setCellValue(strValue);
        }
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
