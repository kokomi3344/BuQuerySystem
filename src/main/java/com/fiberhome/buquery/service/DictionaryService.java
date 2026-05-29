package com.fiberhome.buquery.service;

import com.fiberhome.buquery.entity.DictionaryEntity;
import java.util.List;

/**
 * 字典服务接口
 * 负责数据字典的增删改查操作，提供字典值的查询和转换功能
 */
public interface DictionaryService {
    /**
     * 创建字典记录
     * 
     * @param dictionary 字典实体
     * @return 新创建的字典ID
     */
    Integer createDictionary(DictionaryEntity dictionary);
    
    /**
     * 创建字典记录（别名方法）
     * 
     * @param dictionary 字典实体
     * @return 新创建的字典ID
     */
    Integer create(DictionaryEntity dictionary);
    
    /**
     * 根据ID获取字典详情
     * 
     * @param id 字典ID
     * @return 字典实体
     */
    DictionaryEntity getDictionaryById(Integer id);
    
    /**
     * 根据类型获取字典列表
     * 
     * @param type 字典类型
     * @return 字典列表
     */
    List<DictionaryEntity> getDictionaryList(String type);
    
    /**
     * 根据类型和编码获取字典
     * 
     * @param type 字典类型
     * @param code 字典编码
     * @return 字典实体
     */
    DictionaryEntity getDictionaryByTypeAndCode(String type, String code);
    
    /**
     * 根据类型和编码获取字典名称
     * 
     * @param type 字典类型
     * @param code 字典编码
     * @return 字典名称
     */
    String getDictionaryName(String type, String code);
    
    /**
     * 更新字典信息
     * 
     * @param dictionary 字典实体
     */
    void updateDictionary(DictionaryEntity dictionary);
    
    /**
     * 删除字典
     * 
     * @param id 字典ID
     */
    void deleteDictionary(Integer id);
}
