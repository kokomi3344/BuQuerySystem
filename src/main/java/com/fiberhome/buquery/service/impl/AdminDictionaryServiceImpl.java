package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.dao.DictionaryDao;
import com.fiberhome.buquery.entity.DictionaryEntity;
import com.fiberhome.buquery.service.AdminDictionaryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 后台管理字典服务实现类
 * 提供字典的增删改查功能
 */
@Service
public class AdminDictionaryServiceImpl implements AdminDictionaryService {
    
    private static final Logger logger = LoggerFactory.getLogger(AdminDictionaryServiceImpl.class);
    
    @Autowired
    private DictionaryDao dictionaryDao;
    
    @Override
    public Map<String, Object> getDictionaryList(String keyword, Integer pageNo, Integer pageItems) {
        try {
            Page page = new Page();
            page.setPageNo(pageNo != null ? pageNo : 1);
            page.setPageItems(pageItems != null ? pageItems : 10);
            
            List<DictionaryEntity> list = dictionaryDao.getList(page, keyword);
            long total = dictionaryDao.getCount(keyword);
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", list);
            result.put("total", total);
            
            return result;
        } catch (SQLException e) {
            logger.error("获取字典列表失败", e);
            throw new BusinessException("获取字典列表失败");
        }
    }
    
    @Override
    public DictionaryEntity getDictionaryById(Integer id) {
        try {
            return dictionaryDao.getById(id);
        } catch (SQLException e) {
            logger.error("获取字典详情失败", e);
            throw new BusinessException("获取字典详情失败");
        }
    }
    
    @Override
    @Transactional
    public void createDictionary(DictionaryEntity entity) {
        try {
            entity.setCreateUser("-1");
            entity.setCreateTime(System.currentTimeMillis()/1000);
            dictionaryDao.create(entity);
        } catch (SQLException e) {
            logger.error("创建字典失败", e);
            throw new BusinessException("创建字典失败");
        }
    }
    
    @Override
    @Transactional
    public void updateDictionary(DictionaryEntity entity) {
        try {
            dictionaryDao.update(entity);
        } catch (SQLException e) {
            logger.error("更新字典失败", e);
            throw new BusinessException("更新字典失败");
        }
    }
    
    @Override
    @Transactional
    public void deleteDictionary(Integer id) {
        try {
            dictionaryDao.delete(id);
        } catch (SQLException e) {
            logger.error("删除字典失败", e);
            throw new BusinessException("删除字典失败");
        }
    }
}
