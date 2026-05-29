package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.KeywordResourceEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class KeywordResourceDao {

    private static final Logger logger = LoggerFactory.getLogger(KeywordResourceDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<KeywordResourceEntity> getAllKeywordResources() {
        String sql = "SELECT id, keyword, resource_code as resourceCode, resource_name as resourceName, " +
                     "create_time as createTime, update_time as updateTime FROM keyword_resource ORDER BY keyword, resource_code";
        logger.info("SQL: {}", sql);
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            KeywordResourceEntity entity = new KeywordResourceEntity();
            entity.setId(rs.getInt("id"));
            entity.setKeyword(rs.getString("keyword"));
            entity.setResourceCode(rs.getString("resourceCode"));
            entity.setResourceName(rs.getString("resourceName"));
            entity.setCreateTime(rs.getLong("createTime"));
            entity.setUpdateTime(rs.getLong("updateTime"));
            return entity;
        });
    }

    public List<KeywordResourceEntity> getResourcesByKeyword(String keyword) {
        String sql = "SELECT id, keyword, resource_code as resourceCode, resource_name as resourceName, " +
                     "create_time as createTime, update_time as updateTime FROM keyword_resource WHERE keyword = ? ORDER BY resource_code";
        logger.info("SQL: {}", sql);
        logger.info("参数: keyword={}", keyword);
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            KeywordResourceEntity entity = new KeywordResourceEntity();
            entity.setId(rs.getInt("id"));
            entity.setKeyword(rs.getString("keyword"));
            entity.setResourceCode(rs.getString("resourceCode"));
            entity.setResourceName(rs.getString("resourceName"));
            entity.setCreateTime(rs.getLong("createTime"));
            entity.setUpdateTime(rs.getLong("updateTime"));
            return entity;
        }, keyword);
    }
}