package com.fiberhome.buquery.service;

import com.fiberhome.buquery.common.Page;
import java.util.List;
import java.util.Map;

/**
 * 结果服务接口
 * 负责动态结果数据的保存、查询、删除和表结构管理
 */
public interface ResultService {
    /**
     * 保存结果数据到动态结果表
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     * @param taskId 任务ID
     * @param opId 操作ID
     * @param data 结果数据映射
     */
    void saveResult(String resultTable, String resourceCode, Integer taskId, Integer opId, Map<String, Object> data);
    
    /**
     * 分页查询结果数据
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     * @param taskId 任务ID
     * @param page 分页对象
     * @return 结果数据列表
     */
    List<Map<String, Object>> getResultList(String resultTable, String resourceCode, Integer taskId, Page page);
    
    /**
     * 查询结果数据总数
     * 
     * @param resultTable 结果表名
     * @param taskId 任务ID
     * @return 结果总数
     */
    long getResultCount(String resultTable, Integer taskId);
    
    /**
     * 动态查询结果数据
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     * @param taskId 任务ID
     * @param fields 要查询的字段列表
     * @param page 分页对象
     * @return 结果数据列表
     */
    List<Map<String, Object>> queryDynamic(String resultTable, String resourceCode, Integer taskId, List<String> fields, Page page);
    
    /**
     * 根据任务ID删除结果数据
     * 
     * @param resultTable 结果表名
     * @param taskId 任务ID
     */
    void deleteByTaskId(String resultTable, Integer taskId);
    
    /**
     * 检查结果表是否存在
     * 
     * @param resultTable 结果表名
     * @return 表是否存在
     */
    boolean resultTableExists(String resultTable);
    
    /**
     * 创建动态结果表
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     */
    void createResultTable(String resultTable, String resourceCode);
    
    /**
     * 查询任务的所有结果数据（不分页）
     * 
     * @param resultTable 结果表名
     * @param resourceCode 资源编码
     * @param taskId 任务ID
     * @return 所有结果数据列表
     */
    List<Map<String, Object>> getAllResultList(String resultTable, String resourceCode, Integer taskId);
}
