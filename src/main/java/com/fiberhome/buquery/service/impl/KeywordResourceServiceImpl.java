package com.fiberhome.buquery.service.impl;

import com.fiberhome.buquery.dao.KeywordResourceDao;
import com.fiberhome.buquery.entity.KeywordResourceEntity;
import com.fiberhome.buquery.service.KeywordResourceService;
import com.fiberhome.buquery.common.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KeywordResourceServiceImpl implements KeywordResourceService {

    private static final Logger logger = LoggerFactory.getLogger(KeywordResourceServiceImpl.class);

    @Autowired
    private KeywordResourceDao keywordResourceDao;

    @Override
    public Map<String, List<Map<String, String>>> getKeywordResourceMap() {
        try {
            List<KeywordResourceEntity> entities = keywordResourceDao.getAllKeywordResources();
            Map<String, List<Map<String, String>>> result = new HashMap<>();
            
            for (KeywordResourceEntity entity : entities) {
                String keyword = entity.getKeyword();
                if (!result.containsKey(keyword)) {
                    result.put(keyword, new ArrayList<>());
                }
                Map<String, String> resource = new HashMap<>();
                resource.put("code", entity.getResourceCode());
                resource.put("name", entity.getResourceName());
                result.get(keyword).add(resource);
            }
            
            return result;
        } catch (Exception e) {
            logger.error("获取关键词资源映射失败", e);
            throw new BusinessException("获取关键词资源映射失败");
        }
    }
}
