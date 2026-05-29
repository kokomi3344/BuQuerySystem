package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.dao.DictionaryDao;
import com.fiberhome.buquery.entity.DictionaryEntity;
import com.fiberhome.buquery.service.DictionaryService;
import com.fiberhome.buquery.common.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;

/**
 * 字典服务实现类
 * 实现数据字典的增删改查操作，包含异常处理和日志记录
 */
@Service
public class DictionaryServiceImpl implements DictionaryService {

    private static final Logger logger = LoggerFactory.getLogger(DictionaryServiceImpl.class);

    /** 字典数据访问对象 */
    @Autowired
    private DictionaryDao dictionaryDao;

    /**
     * 创建字典记录
     * 
     * @param dictionary 字典实体
     * @return 新创建的字典ID
     */
    @Override
    public Integer createDictionary(DictionaryEntity dictionary) {
        try {
            return dictionaryDao.create(dictionary);
        } catch (SQLException e) {
            logger.error("创建字典失败", e);
            throw new BusinessException("创建字典失败");
        }
    }

    /**
     * 创建字典记录（别名方法）
     * 
     * @param dictionary 字典实体
     * @return 新创建的字典ID
     */
    @Override
    public Integer create(DictionaryEntity dictionary) {
        try {
            return dictionaryDao.create(dictionary);
        } catch (SQLException e) {
            logger.error("创建字典失败", e);
            throw new BusinessException("创建字典失败");
        }
    }

    /**
     * 根据ID获取字典详情
     * 
     * @param id 字典ID
     * @return 字典实体
     */
    @Override
    public DictionaryEntity getDictionaryById(Integer id) {
        try {
            return dictionaryDao.getById(id);
        } catch (SQLException e) {
            logger.error("获取字典失败", e);
            throw new BusinessException("获取字典失败");
        }
    }

    /**
     * 根据类型获取字典列表
     * 
     * @param type 字典类型
     * @return 字典列表
     */
    @Override
    public List<DictionaryEntity> getDictionaryList(String type) {
        try {
            return dictionaryDao.getDictionaryList(type);
        } catch (SQLException e) {
            logger.error("获取字典列表失败", e);
            throw new BusinessException("获取字典列表失败");
        }
    }

    /**
     * 根据类型和编码获取字典
     * 
     * @param type 字典类型
     * @param code 字典编码
     * @return 字典实体
     */
    @Override
    public DictionaryEntity getDictionaryByTypeAndCode(String type, String code) {
        try {
            return dictionaryDao.getDictionaryByTypeAndCode(type, code);
        } catch (SQLException e) {
            logger.error("获取字典失败", e);
            throw new BusinessException("获取字典失败");
        }
    }

    /**
     * 根据类型和编码获取字典名称
     * 如果找不到对应字典，则返回原始编码
     * 
     * @param type 字典类型
     * @param code 字典编码
     * @return 字典名称
     */
    @Override
    public String getDictionaryName(String type, String code) {
        try {
            DictionaryEntity entity = dictionaryDao.getDictionaryByTypeAndCode(type, code);
            return entity != null ? entity.getName() : code;
        } catch (Exception e) {
            logger.warn("获取字典名称失败: type={}, code={}", type, code, e);
            return code;
        }
    }

    /**
     * 更新字典信息
     * 
     * @param dictionary 字典实体
     */
    @Override
    public void updateDictionary(DictionaryEntity dictionary) {
        try {
            dictionaryDao.update(dictionary);
        } catch (SQLException e) {
            logger.error("更新字典失败", e);
            throw new BusinessException("更新字典失败");
        }
    }

    /**
     * 删除字典
     * 
     * @param id 字典ID
     */
    @Override
    public void deleteDictionary(Integer id) {
        try {
            dictionaryDao.delete(id);
        } catch (SQLException e) {
            logger.error("删除字典失败", e);
            throw new BusinessException("删除字典失败");
        }
    }
}
