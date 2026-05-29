package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.dao.ResultDao;
import com.fiberhome.buquery.dao.ResourceFieldMetadataDao;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.service.ResultService;
import com.fiberhome.buquery.common.BusinessException;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Service
public class ResultServiceImpl implements ResultService {

    private static final Logger logger = LoggerFactory.getLogger(ResultServiceImpl.class);

    @Autowired
    private ResultDao resultDao;

    @Autowired
    private ResourceFieldMetadataDao metadataDao;

    @Override
    public void saveResult(String resultTable, String resourceCode, Integer taskId, Integer opId, Map<String, Object> data) {
        try {
            if (resultTable == null || resultTable.isEmpty()) {
                logger.error("结果表名为空，无法保存结果");
                return;
            }
            resultDao.saveResult(resultTable, resourceCode, taskId, opId, data);
        } catch (SQLException e) {
            logger.error("保存结果数据失败", e);
            throw new BusinessException("保存结果数据失败");
        }
    }

    @Override
    public List<Map<String, Object>> getResultList(String resultTable, String resourceCode, Integer taskId, Page page) {
        try {
            if (resultTable == null || resultTable.isEmpty()) {
                logger.error("结果表名为空，无法查询结果");
                return java.util.Collections.emptyList();
            }
            return resultDao.getResultList(resultTable, resourceCode, taskId, page);
        } catch (SQLException e) {
            logger.error("获取结果列表失败", e);
            throw new BusinessException("获取结果列表失败");
        }
    }

    @Override
    public long getResultCount(String resultTable, Integer taskId) {
        try {
            if (resultTable == null || resultTable.isEmpty()) {
                return 0;
            }
            return resultDao.getResultCount(resultTable, taskId);
        } catch (SQLException e) {
            logger.error("获取结果数量失败", e);
            throw new BusinessException("获取结果数量失败");
        }
    }

    @Override
    public List<Map<String, Object>> queryDynamic(String resultTable, String resourceCode, Integer taskId, List<String> fields, Page page) {
        try {
            if (resultTable == null || resultTable.isEmpty()) {
                return java.util.Collections.emptyList();
            }
            return resultDao.queryDynamic(resultTable, resourceCode, taskId, fields, page);
        } catch (SQLException e) {
            logger.error("动态查询结果失败", e);
            throw new BusinessException("动态查询结果失败");
        }
    }

    @Override
    public void deleteByTaskId(String resultTable, Integer taskId) {
        try {
            if (resultTable == null || resultTable.isEmpty()) {
                return;
            }
            resultDao.deleteByTaskId(resultTable, taskId);
        } catch (SQLException e) {
            logger.error("删除任务结果失败", e);
            throw new BusinessException("删除任务结果失败");
        }
    }

    @Override
    public boolean resultTableExists(String resultTable) {
        if (resultTable == null || resultTable.isEmpty()) {
            return false;
        }
        return resultDao.tableExists(resultTable);
    }

    @Override
    public void createResultTable(String resultTable, String resourceCode) {
        try {
            if (resultTable == null || resultTable.isEmpty()) {
                throw new BusinessException("结果表名不能为空");
            }
            List<ResourceFieldMetadataEntity> fields = metadataDao.getByResourceCode(resourceCode);
            resultDao.createResultTable(resultTable, resourceCode, fields);
        } catch (SQLException e) {
            logger.error("创建结果表失败", e);
            throw new BusinessException("创建结果表失败");
        }
    }

    @Override
    public List<Map<String, Object>> getAllResultList(String resultTable, String resourceCode, Integer taskId) {
        try {
            if (resultTable == null || resultTable.isEmpty()) {
                logger.error("结果表名为空，无法查询结果");
                return java.util.Collections.emptyList();
            }
            return resultDao.getAllResultList(resultTable, resourceCode, taskId);
        } catch (SQLException e) {
            logger.error("获取全部结果列表失败", e);
            throw new BusinessException("获取全部结果列表失败");
        }
    }
}
