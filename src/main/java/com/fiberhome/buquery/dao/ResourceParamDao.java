package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.entity.ResourceParamEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;

/**
 * 资源参数数据访问层
 * 负责resource_param表的增删改查操作
 * 核心功能：
 * 1. 创建资源参数映射（用户查询类型与API请求参数的转换关系）
 * 2. 根据资源编码、查询类型查询参数映射
 * 3. 更新和删除参数映射
 * 
 * 业务说明：
 * 用户在前端选择的查询类型（如"手机号"）与第三方接口实际请求的参数名（如"mobile"）可能不同
 * 该表存储这种映射关系，用于请求第三方接口时进行参数转换
 */
@Repository
public class ResourceParamDao {

    private static final Logger logger = LoggerFactory.getLogger(ResourceParamDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 资源参数实体行映射器，将 ResultSet 转换为 ResourceParamEntity */
    private final RowMapper<ResourceParamEntity> rowMapper = (rs, rowNum) -> {
        ResourceParamEntity entity = new ResourceParamEntity();
        entity.setId(rs.getInt("id"));
        entity.setResourceCode(rs.getString("resource_code"));
        entity.setQueryType(rs.getString("query_type"));
        entity.setApiQueryType(rs.getString("api_query_type"));
        entity.setApiQueryTypeCn(rs.getString("api_query_type_cn"));
        entity.setIsTimeField(rs.getObject("is_time_field") != null ? rs.getInt("is_time_field") : 0);
        entity.setCreateTime(rs.getLong("create_time"));
        entity.setUpdateTime(rs.getLong("update_time"));
        entity.setDeleteFlag(rs.getInt("delete_flag"));
        return entity;
    };

    /**
     * 创建资源参数映射
     * 插入参数映射记录到 resource_param 表，如果唯一约束冲突则更新，返回生成的 id
     * @param entity 资源参数实体
     * @return 新生成的参数映射 ID
     */
    public Integer create(ResourceParamEntity entity) throws SQLException {
        String sql = "INSERT INTO resource_param (resource_code, query_type, api_query_type, api_query_type_cn, is_time_field, " +
                "create_time, update_time, delete_flag) VALUES (?, ?, ?, ?, ?, ?, ?, 0) " +
                "ON CONFLICT (resource_code, query_type, api_query_type) DO UPDATE SET " +
                "api_query_type_cn = EXCLUDED.api_query_type_cn, " +
                "is_time_field = EXCLUDED.is_time_field, " +
                "update_time = EXCLUDED.update_time " +
                "RETURNING id";
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, queryType={}, apiQueryType={}, apiQueryTypeCn={}, isTimeField={}",
                entity.getResourceCode(), entity.getQueryType(), entity.getApiQueryType(), 
                entity.getApiQueryTypeCn(), entity.getIsTimeField());
        return jdbcTemplate.queryForObject(sql, Integer.class,
                entity.getResourceCode(),
                entity.getQueryType(),
                entity.getApiQueryType(),
                entity.getApiQueryTypeCn(),
                entity.getIsTimeField() != null ? entity.getIsTimeField() : 0,
                entity.getCreateTime(),
                entity.getUpdateTime());
    }

    /**
     * 根据ID查询参数映射详情
     * 只查询未删除的记录（delete_flag=0）
     * @param id 参数映射ID
     * @return 资源参数实体，找不到则返回null
     */
    public ResourceParamEntity getById(Integer id) throws SQLException {
        String sql = "SELECT id, resource_code, query_type, api_query_type, create_time, update_time, delete_flag " +
                "FROM resource_param WHERE id = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: id={}", id);
        return jdbcTemplate.queryForObject(sql, rowMapper, id);
    }

    /**
     * 根据资源编码查询所有参数映射
     * 用于获取某个资源支持的所有查询类型
     * @param resourceCode 资源编码
     * @return 资源参数列表
     */
    public List<ResourceParamEntity> getByResourceCode(String resourceCode) throws SQLException {
        String sql = "SELECT id, resource_code, query_type, api_query_type, create_time, update_time, delete_flag,api_query_type_cn,is_time_field " +
                "FROM resource_param WHERE resource_code = ? AND delete_flag = 0 ORDER BY id";
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}", resourceCode);
        return jdbcTemplate.query(sql, rowMapper, resourceCode);
    }

    /**
     * 分页查询资源参数列表
     * @param page 分页对象
     * @param resourceCode 资源编码
     * @return 资源参数列表
     */
    public List<ResourceParamEntity> getList(Page page, String resourceCode) throws SQLException {
        String sql = "SELECT id, resource_code, query_type, api_query_type, api_query_type_cn, is_time_field, create_time, update_time, delete_flag " +
                "FROM resource_param WHERE delete_flag = 0";
        List<Object> params = new java.util.ArrayList<>();
        
        if (resourceCode != null && !resourceCode.isEmpty()) {
            sql += " AND resource_code = ?";
            params.add(resourceCode);
        }
        
        sql += " ORDER BY id LIMIT ? OFFSET ?";
        params.add(page.getPageItems());
        params.add((page.getPageNo() - 1) * page.getPageItems());
        
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, pageNo={}, pageItems={}", resourceCode, page.getPageNo(), page.getPageItems());
        return jdbcTemplate.query(sql, rowMapper, params.toArray());
    }

    /**
     * 统计资源参数总数
     * @param resourceCode 资源编码
     * @return 总数
     */
    public long getCount(String resourceCode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM resource_param WHERE delete_flag = 0";
        List<Object> params = new java.util.ArrayList<>();
        
        if (resourceCode != null && !resourceCode.isEmpty()) {
            sql += " AND resource_code = ?";
            params.add(resourceCode);
        }
        
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}", resourceCode);
        return jdbcTemplate.queryForObject(sql, Long.class, params.toArray());
    }

    /**
     * 根据资源编码和查询类型查询参数映射
     * @param resourceCode 资源编码
     * @param queryType 查询类型
     * @return 资源参数列表
     */
    public List<ResourceParamEntity> getByResourceCodeAndQueryType(String resourceCode, String queryType) throws SQLException {
        String sql = "SELECT id, resource_code, query_type, api_query_type, create_time, update_time, delete_flag,api_query_type_cn,is_time_field " +
                "FROM resource_param WHERE resource_code = ? AND query_type = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: resourceCode={}, queryType={}", resourceCode, queryType);
        return jdbcTemplate.query(sql, rowMapper, resourceCode, queryType);
    }

    /**
     * 根据资源编码和查询类型查询单条参数映射
     * 如果有多条记录，只返回第一条
     * @param resourceCode 资源编码
     * @param queryType 查询类型
     * @return 资源参数实体，找不到则返回null
     */
    public ResourceParamEntity getOneByResourceCodeAndQueryType(String resourceCode, String queryType) throws SQLException {
        String sql = "SELECT id, resource_code, query_type, api_query_type, create_time, update_time, delete_flag " +
                "FROM resource_param WHERE resource_code = ? AND query_type = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: resourceCode={}, queryType={}", resourceCode, queryType);
        List<ResourceParamEntity> list = jdbcTemplate.query(sql, rowMapper, resourceCode, queryType);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 根据查询类型查询所有资源的参数映射
     * 用于获取支持某种查询类型的所有资源
     * @param queryType 查询类型
     * @return 资源参数列表
     */
    public List<ResourceParamEntity> getByQueryType(String queryType) throws SQLException {
        String sql = "SELECT id, resource_code, query_type, api_query_type, create_time, update_time, delete_flag " +
                "FROM resource_param WHERE query_type = ? AND delete_flag = 0 ORDER BY resource_code";
        logger.info("SQL: {}", sql);
        logger.info("参数: queryType={}", queryType);
        return jdbcTemplate.query(sql, rowMapper, queryType);
    }

    /**
     * 查询所有参数映射
     * 按资源编码和id排序
     * @return 所有资源参数列表
     */
    public List<ResourceParamEntity> getAll() throws SQLException {
        String sql = "SELECT id, resource_code, query_type, api_query_type, api_query_type_cn, is_time_field, create_time, update_time, delete_flag " +
                "FROM resource_param WHERE delete_flag = 0 ORDER BY resource_code, id";
        logger.info("SQL: {}", sql);
        return jdbcTemplate.query(sql, rowMapper);
    }

    /**
     * 更新资源参数映射
     * @param entity 资源参数实体
     */
    public void update(ResourceParamEntity entity) throws SQLException {
        String sql = "UPDATE resource_param SET resource_code = ?, query_type = ?, api_query_type = ?, api_query_type_cn = ?, is_time_field = ?, " +
                "update_time = ? WHERE id = ?";
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, queryType={}, apiQueryType={}, apiQueryTypeCn={}, isTimeField={}, id={}",
                entity.getResourceCode(), entity.getQueryType(), entity.getApiQueryType(), 
                entity.getApiQueryTypeCn(), entity.getIsTimeField(), entity.getId());
        jdbcTemplate.update(sql,
                entity.getResourceCode(),
                entity.getQueryType(),
                entity.getApiQueryType(),
                entity.getApiQueryTypeCn(),
                entity.getIsTimeField() != null ? entity.getIsTimeField() : 0,
                entity.getUpdateTime(),
                entity.getId());
    }

    /**
     * 逻辑删除参数映射（根据ID）
     * 将delete_flag设置为1，不真正删除数据
     * @param id 参数映射ID
     */
    public void delete(Integer id) throws SQLException {
        String sql = "UPDATE resource_param SET delete_flag = 1, update_time = ? WHERE id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: id={}", id);
        jdbcTemplate.update(sql, now, id);
    }

    /**
     * 逻辑删除资源的所有参数映射（根据资源编码）
     * 将delete_flag设置为1，不真正删除数据
     * @param resourceCode 资源编码
     */
    public void deleteByResourceCode(String resourceCode) throws SQLException {
        String sql = "UPDATE resource_param SET delete_flag = 1, update_time = ? WHERE resource_code = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: resourceCode={}", resourceCode);
        jdbcTemplate.update(sql, now, resourceCode);
    }
}
