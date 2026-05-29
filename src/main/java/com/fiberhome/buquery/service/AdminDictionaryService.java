package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.DictionaryEntity;

import java.util.Map;

/**
 * 后台管理字典服务接口
 * 提供字典的增删改查功能
 */
public interface AdminDictionaryService {
    
    /**
     * 分页查询字典列表
     * 
     * @param dictType 字典类型
     * @param pageNo 页码
     * @param pageItems 每页数量
     * @return 包含 list 和 total 的 Map
     */
    Map<String, Object> getDictionaryList(String keyword, Integer pageNo, Integer pageItems);
    
    /**
     * 根据 ID 获取字典详情
     * 
     * @param id 字典 ID
     * @return 字典实体
     */
    DictionaryEntity getDictionaryById(Integer id);
    
    /**
     * 创建字典
     * 
     * @param entity 字典实体
     */
    void createDictionary(DictionaryEntity entity);
    
    /**
     * 更新字典
     * 
     * @param entity 字典实体
     */
    void updateDictionary(DictionaryEntity entity);
    
    /**
     * 删除字典
     * 
     * @param id 字典 ID
     */
    void deleteDictionary(Integer id);
}
