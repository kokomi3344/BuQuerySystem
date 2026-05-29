package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 资源数据访问层
 * 负责resource表的增删改查操作
 * 核心功能：
 * 1. 创建资源、查询资源详情
 * 2. 分页查询资源列表（支持关键词搜索）
 * 3. 更新资源信息和状态
 * 4. 逻辑删除资源
 * 5. 查询所有启用状态的资源
 */
@Repository
public class ResourceDao {

    private static final Logger logger = LoggerFactory.getLogger(ResourceDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 资源实体行映射器，将ResultSet转换为ResourceEntity */
    private final RowMapper<ResourceEntity> rowMapper = (rs, rowNum) -> {
        ResourceEntity entity = new ResourceEntity();
        entity.setId(rs.getInt("id"));
        entity.setResourceCode(rs.getString("resource_code"));
        entity.setResourceName(rs.getString("resource_name"));
        entity.setApiUrl(rs.getString("api_url"));
        entity.setApiMethod(rs.getString("api_method"));
        entity.setResultTable(rs.getString("result_table"));
        entity.setApiRemark(rs.getString("api_remark"));
        entity.setNeedSchema(rs.getObject("need_schema") != null ? rs.getInt("need_schema") : 0);
        entity.setNeedToken(rs.getInt("need_token"));
        entity.setTokenUrl(rs.getString("token_url"));
        entity.setNeedTimeFilter(rs.getObject("time_filter") != null ? rs.getInt("time_filter") : 0);
        entity.setStatus(rs.getInt("status"));
        entity.setSortOrder(rs.getInt("sort_order"));
        entity.setCreateUser(rs.getString("create_user"));
        entity.setCreateTime(rs.getLong("create_time"));
        entity.setUpdateUser(rs.getString("update_user"));
        entity.setUpdateTime(rs.getObject("update_time") != null ? rs.getLong("update_time") : null);
        entity.setDeleteFlag(rs.getInt("delete_flag"));
        return entity;
    };

    /**
     * 创建新资源
     * 插入资源记录到resource表，返回生成的id
     * @param entity 资源实体
     * @return 新生成的资源ID
     */
    public Integer create(ResourceEntity entity) throws SQLException {
        String sql = "INSERT INTO resource (resource_code, resource_name, api_url, api_method, result_table, api_remark, " +
                "need_schema, need_token, time_filter, status, sort_order, create_user, create_time, delete_flag) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0) RETURNING id";
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, resourceName={}, resultTable={}, createUser={}, createTime={}",
                entity.getResourceCode(), entity.getResourceName(), entity.getResultTable(),
                entity.getCreateUser(), entity.getCreateTime());
        return jdbcTemplate.queryForObject(sql, Integer.class,
                entity.getResourceCode(),
                entity.getResourceName(),
                entity.getApiUrl(),
                entity.getApiMethod() != null ? entity.getApiMethod() : "POST",
                entity.getResultTable(),
                entity.getApiRemark(),
                entity.getNeedSchema() != null ? entity.getNeedSchema() : 0,
                entity.getNeedToken() != null ? entity.getNeedToken() : 1,
                entity.getNeedTimeFilter() != null ? entity.getNeedTimeFilter() : 0,
                entity.getStatus() != null ? entity.getStatus() : 1,
                entity.getSortOrder() != null ? entity.getSortOrder() : 0,
                -1,
                entity.getCreateTime());
    }

    /**
     * 根据资源ID查询资源详情
     * 只查询未删除的记录（delete_flag=0）
     * @param id 资源ID
     * @return 资源实体，找不到则返回null
     */
    public ResourceEntity getById(Integer id) throws SQLException {
        String sql = "SELECT id, resource_code, resource_name, api_url, api_method, result_table, api_remark, " +
                "need_schema, need_token, token_url, status, sort_order, create_user, create_time, " +
                "update_user, update_time, delete_flag FROM resource WHERE id = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: id={}", id);
        return jdbcTemplate.queryForObject(sql, rowMapper, id);
    }

    /**
     * 根据资源编码查询资源详情
     * 只查询未删除的记录（delete_flag=0）
     * @param resourceCode 资源编码
     * @return 资源实体，找不到则返回null
     */
    public ResourceEntity getByResourceCode(String resourceCode) throws SQLException {
        String sql = "SELECT id, resource_code, resource_name, api_url, api_method, result_table, api_remark, " +
                "need_schema, need_token, token_url, status, sort_order, create_user, create_time, " +
                "update_user, update_time, delete_flag,time_filter FROM resource WHERE resource_code = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: resourceCode={}", resourceCode);
        return jdbcTemplate.queryForObject(sql, rowMapper, resourceCode);
    }

    /**
     * 查询所有启用状态的资源
     * 按sort_order和id排序，用于任务执行时获取可用资源列表
     * @return 启用状态的资源列表
     */
    public List<ResourceEntity> getAll() throws SQLException {
        String sql = "SELECT id, resource_code, resource_name, api_url, api_method, result_table, api_remark, " +
                "need_schema, need_token, token_url, status, sort_order, create_user, create_time, " +
                "update_user, update_time, delete_flag,time_filter FROM resource WHERE delete_flag = 0 AND status = 1 " +
                "ORDER BY sort_order, id";
        logger.info("SQL: {}", sql);
        return jdbcTemplate.query(sql, rowMapper);
    }

    /**
     * 更新资源信息
     * @param entity 资源实体
     */
    public void update(ResourceEntity entity) throws SQLException {
        String sql = "UPDATE resource SET resource_name = ?, api_url = ?, " +
                "api_method = ?, result_table = ?, api_remark = ?, need_schema = ?, need_token = ?, time_filter = ?, status = ?, " +
                "sort_order = ?, update_time = ? WHERE resource_code = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, resourceName={}, resultTable={}",
                entity.getResourceCode(), entity.getResourceName(), entity.getResultTable());
        jdbcTemplate.update(sql,
                entity.getResourceName(),
                entity.getApiUrl(),
                entity.getApiMethod(),
                entity.getResultTable(),
                entity.getApiRemark(),
                entity.getNeedSchema(),
                entity.getNeedToken(),
                entity.getNeedTimeFilter(),
                entity.getStatus(),
                entity.getSortOrder(),
                now,
                entity.getResourceCode());
    }

    /**
     * 逻辑删除资源（根据ID）
     * 将delete_flag设置为1，不真正删除数据
     * @param id 资源ID
     */
    public void delete(Integer id) throws SQLException {
        String sql = "UPDATE resource SET delete_flag = 1, update_time = ? WHERE id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: id={}", id);
        jdbcTemplate.update(sql, now, id);
    }

    /**
     * 逻辑删除资源（根据资源编码）
     * 将delete_flag设置为1，不真正删除数据
     * @param resourceCode 资源编码
     */
    public void deleteByResourceCode(String resourceCode,Integer id) throws SQLException {
        String sql = "UPDATE resource SET delete_flag = 1, update_time = ? WHERE resource_code = ? and id=?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: resourceCode={}", resourceCode);
        jdbcTemplate.update(sql, now, resourceCode,id);
    }

    /**
     * 分页查询资源列表
     * 支持按资源编码或资源名称模糊搜索
     * @param page 分页参数（可选，为null则不分页）
     * @param keyword 搜索关键词（可选）
     * @return 资源列表
     */
    public List<ResourceEntity> getList(Page page, String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, resource_code, resource_name, api_url, api_method, result_table, api_remark, " +
                "need_schema, need_token, token_url, time_filter, status, sort_order, create_user, create_time, " +
                "update_user, update_time, delete_flag FROM resource WHERE delete_flag = 0");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (resource_code LIKE ? OR resource_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }

        sql.append(" ORDER BY create_time desc ");

        if (page != null) {
            sql.append(" LIMIT ? OFFSET ?");
            params.add(page.getPageItems());
            params.add(page.getOffset());
        }

        logger.info("SQL: {}", sql.toString());
        logger.info("参数: {}", params);
        return jdbcTemplate.query(sql.toString(), params.toArray(), rowMapper);
    }

    /**
     * 统计符合条件的资源总数
     * @param keyword 搜索关键词（可选）
     * @return 符合条件的资源总数
     */
    public long getCount(String keyword) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM resource WHERE delete_flag = 0");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (resource_code LIKE ? OR resource_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }

        logger.info("SQL: {}", sql.toString());
        logger.info("参数: {}", params);
        return jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Long.class);
    }

    /**
     * 更新资源状态
     * @param resourceCode 资源编码
     * @param status 新状态（1-启用，0-禁用）
     */
    public void updateStatus(String resourceCode, Integer status) throws SQLException {
        String sql = "UPDATE resource SET status = ?, update_time = ? WHERE resource_code = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, status={}", resourceCode, status);
        jdbcTemplate.update(sql, status, now, resourceCode);
    }

    public boolean checkResourceCodeDuplicate(String resourceCode, String excludeResourceCode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM resource WHERE resource_code = ? AND delete_flag = 0";
        List<Object> params = new ArrayList<>();
        params.add(resourceCode);
        
        if (excludeResourceCode != null && !excludeResourceCode.isEmpty()) {
            sql += " AND resource_code != ?";
            params.add(excludeResourceCode);
        }
        
        logger.info("SQL: {}", sql);
        Long count = jdbcTemplate.queryForObject(sql, params.toArray(), Long.class);
        return count != null && count > 0;
    }

    public boolean checkApiUrlDuplicate(String apiUrl, String excludeResourceCode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM resource WHERE api_url = ? AND delete_flag = 0";
        List<Object> params = new ArrayList<>();
        params.add(apiUrl);
        
        if (excludeResourceCode != null && !excludeResourceCode.isEmpty()) {
            sql += " AND resource_code != ?";
            params.add(excludeResourceCode);
        }
        
        logger.info("SQL: {}", sql);
        Long count = jdbcTemplate.queryForObject(sql, params.toArray(), Long.class);
        return count != null && count > 0;
    }

    /**
     * 根据查询类型列表查询资源编码
     * @param queryTypes 查询类型列表
     * @return 资源编码列表
     */
    public List<String> findResourceCodesByQueryTypes(List<String> queryTypes) throws SQLException {
        if (queryTypes == null || queryTypes.isEmpty()) {
            return new ArrayList<>();
        }
        
        StringBuilder sql = new StringBuilder(
            "SELECT DISTINCT rp.resource_code " +
            "FROM resource_param rp " +
            "INNER JOIN resource r ON rp.resource_code = r.resource_code " +
            "WHERE rp.query_type IN ("
        );
        
        // 构建 IN 子句的参数占位符
        for (int i = 0; i < queryTypes.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append("?");
        }
        
        sql.append(") AND rp.delete_flag = 0 AND r.delete_flag = 0 AND r.status = 1");
        
        List<Object> params = new ArrayList<>(queryTypes);
        logger.info("SQL: {}", sql.toString());
        logger.info("参数：{}", params);
        
        return jdbcTemplate.queryForList(sql.toString(), String.class, params.toArray());
    }

    /**
     * 根据资源编码列表分页查询资源
     * @param page 分页参数
     * @param keyword 搜索关键词
     * @param resourceCodes 资源编码列表
     * @return 资源列表
     */
    public List<ResourceEntity> getListByResourceCodes(Page page, String keyword, List<String> resourceCodes) throws SQLException {
        StringBuilder sql = new StringBuilder(
            "SELECT id, resource_code, resource_name, api_url, api_method, result_table, api_remark, " +
            "need_schema, need_token, token_url, time_filter, status, sort_order, create_user, create_time, " +
            "update_user, update_time, delete_flag FROM resource WHERE delete_flag = 0"
        );
        List<Object> params = new ArrayList<>();
        
        // 添加资源编码过滤
        if (resourceCodes != null && !resourceCodes.isEmpty()) {
            sql.append(" AND resource_code IN (");
            for (int i = 0; i < resourceCodes.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append("?");
            }
            sql.append(")");
            params.addAll(resourceCodes);
        }
        
        // 添加关键词过滤
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (resource_code LIKE ? OR resource_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        
        sql.append(" ORDER BY sort_order, id");
        
        if (page != null) {
            sql.append(" LIMIT ? OFFSET ?");
            params.add(page.getPageItems());
            params.add(page.getOffset());
        }
        
        logger.info("SQL: {}", sql.toString());
        logger.info("参数：{}", params);
        
        return jdbcTemplate.query(sql.toString(), params.toArray(), rowMapper);
    }

    /**
     * 根据资源编码列表统计资源总数
     * @param keyword 搜索关键词
     * @param resourceCodes 资源编码列表
     * @return 资源总数
     */
    public long getCountByResourceCodes(String keyword, List<String> resourceCodes) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM resource WHERE delete_flag = 0");
        List<Object> params = new ArrayList<>();
        
        // 添加资源编码过滤
        if (resourceCodes != null && !resourceCodes.isEmpty()) {
            sql.append(" AND resource_code IN (");
            for (int i = 0; i < resourceCodes.size(); i++) {
                if (i > 0) {
                    sql.append(", ");
                }
                sql.append("?");
            }
            sql.append(")");
            params.addAll(resourceCodes);
        }
        
        // 添加关键词过滤
        if (keyword != null && !keyword.isEmpty()) {
            sql.append(" AND (resource_code LIKE ? OR resource_name LIKE ?)");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        
        logger.info("SQL: {}", sql.toString());
        logger.info("参数：{}", params);
        
        return jdbcTemplate.queryForObject(sql.toString(), params.toArray(), Long.class);
    }

    public boolean checkResourceNameDuplicate(String resourceName, String excludeResourceCode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM resource WHERE resource_name = ? AND delete_flag = 0";
        List<Object> params = new ArrayList<>();
        params.add(resourceName);
        
        if (excludeResourceCode != null && !excludeResourceCode.isEmpty()) {
            sql += " AND resource_code != ?";
            params.add(excludeResourceCode);
        }
        
        logger.info("SQL: {}", sql);
        Long count = jdbcTemplate.queryForObject(sql, params.toArray(), Long.class);
        return count != null && count > 0;
    }

    public boolean checkResultTableDuplicate(String resultTable, String excludeResourceCode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM resource WHERE result_table = ? AND delete_flag = 0";
        List<Object> params = new ArrayList<>();
        params.add(resultTable);
        
        if (excludeResourceCode != null && !excludeResourceCode.isEmpty()) {
            sql += " AND resource_code != ?";
            params.add(excludeResourceCode);
        }
        
        logger.info("SQL: {}", sql);
        Long count = jdbcTemplate.queryForObject(sql, params.toArray(), Long.class);
        return count != null && count > 0;
    }
}
