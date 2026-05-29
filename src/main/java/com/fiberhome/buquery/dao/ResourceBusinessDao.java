package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.ResourceBusinessEntity;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

/**
 * 资源业务关联数据访问层
 * 负责 resource_business 表的增删改查操作
 * 核心功能：
 * 1. 根据业务 ID 查询关联的资源列表
 * 2. 根据资源编码查询关联的业务列表
 * 3. 新增资源业务关联
 * 4. 删除资源的所有业务关联
 * 
 * 业务说明：
 * 该表用于建立资源与业务分类之间的多对多关联关系
 * 一个资源可以属于多个业务分类，一个业务分类可以包含多个资源
 */
@Repository
public class ResourceBusinessDao {
    private static final Logger logger = LoggerFactory.getLogger(ResourceBusinessDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 根据业务 ID 查询关联的资源列表
     * 关联 resource 表获取资源名称、备注、排序等信息
     * 只查询启用状态且未删除的资源
     * @param businessId 业务 ID
     * @return 资源业务关联列表
     */
    public List<ResourceBusinessEntity> findByBusinessId(Integer businessId) throws SQLException {
        try {
            String sql = "SELECT rb.id, rb.resource_code, rb.business_id, rb.create_time, rb.update_time, rb.delete_flag, " +
                    "r.resource_name, r.api_remark, r.sort_order, r.time_filter " +
                    "FROM resource_business rb " +
                    "INNER JOIN resource r ON rb.resource_code = r.resource_code " +
                    "WHERE rb.business_id = ? AND rb.delete_flag = 0 AND r.status = 1 AND r.delete_flag = 0 " +
                    "ORDER BY r.sort_order";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ResourceBusinessEntity.class), businessId);
        } catch (Exception e) {
            logger.error("根据 businessId 查询资源业务关联失败", e);
            throw new SQLException("根据 businessId 查询资源业务关联失败：" + e.getMessage());
        }
    }

    /**
     * 根据资源编码查询关联的业务列表
     * @param resourceCode 资源编码
     * @return 资源业务关联列表
     */
    public List<ResourceBusinessEntity> findByResourceCode(String resourceCode) throws SQLException {
        try {
            String sql;
            if (resourceCode == null || resourceCode.trim().isEmpty()) {
                sql = "SELECT rb.id, rb.resource_code, rb.business_id, rb.create_time, rb.update_time, rb.delete_flag, " +
                        "r.resource_name, r.api_remark, r.sort_order, " +
                        "b.business_first, b.business_first_name, " +
                        "b.business_second, b.business_second_name, " +
                        "b.business_third, b.business_third_name " +
                        "FROM resource_business rb " +
                        "LEFT JOIN resource r ON rb.resource_code = r.resource_code " +
                        "LEFT JOIN business b ON rb.business_id = b.business_id " +
                        "WHERE rb.delete_flag = 0 " +
                        "ORDER BY rb.create_time DESC, rb.resource_code DESC";
                return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ResourceBusinessEntity.class));
            } else {
                sql = "SELECT rb.id, rb.resource_code, rb.business_id, rb.create_time, rb.update_time, rb.delete_flag, " +
                        "r.resource_name, r.api_remark, r.sort_order, " +
                        "b.business_first, b.business_first_name, " +
                        "b.business_second, b.business_second_name, " +
                        "b.business_third, b.business_third_name " +
                        "FROM resource_business rb " +
                        "LEFT JOIN resource r ON rb.resource_code = r.resource_code " +
                        "LEFT JOIN business b ON rb.business_id = b.business_id " +
                        "WHERE rb.resource_code = ? AND rb.delete_flag = 0 " +
                        "ORDER BY rb.create_time DESC, rb.resource_code DESC";
                return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ResourceBusinessEntity.class), resourceCode);
            }
        } catch (Exception e) {
            logger.error("根据 resourceCode 查询资源业务关联失败", e);
            throw new SQLException("根据 resourceCode 查询资源业务关联失败：" + e.getMessage());
        }
    }

    /**
     * 根据资源编码和业务 ID 列表查询关联的业务列表
     * @param resourceCode 资源编码
     * @param businessIds 业务 ID 列表
     * @return 资源业务关联列表
     */
    public List<ResourceBusinessEntity> findByResourceCodeAndBusinessIds(String resourceCode, List<Integer> businessIds) throws SQLException {
        try {
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT rb.id, rb.resource_code, rb.business_id, rb.create_time, rb.update_time, rb.delete_flag, ");
            sql.append("r.resource_name, r.api_remark, r.sort_order, ");
            sql.append("b.business_first, b.business_first_name, ");
            sql.append("b.business_second, b.business_second_name, ");
            sql.append("b.business_third, b.business_third_name ");
            sql.append("FROM resource_business rb ");
            sql.append("LEFT JOIN resource r ON rb.resource_code = r.resource_code ");
            sql.append("LEFT JOIN business b ON rb.business_id = b.business_id ");
            sql.append("WHERE rb.delete_flag = 0 ");
            
            if (resourceCode != null && !resourceCode.trim().isEmpty()) {
                sql.append("AND rb.resource_code = ? ");
            }
            
            sql.append("AND rb.business_id IN (");
            for (int i = 0; i < businessIds.size(); i++) {
                sql.append("?");
                if (i < businessIds.size() - 1) {
                    sql.append(",");
                }
            }
            sql.append(") ");
            sql.append("ORDER BY rb.create_time DESC, rb.resource_code DESC");
            
            // 构建参数数组
            List<Object> params = new ArrayList<>();
            if (resourceCode != null && !resourceCode.trim().isEmpty()) {
                params.add(resourceCode);
            }
            params.addAll(businessIds);
            
            return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(ResourceBusinessEntity.class), params.toArray());
        } catch (Exception e) {
            logger.error("根据 resourceCode 和 businessIds 查询资源业务关联失败", e);
            throw new SQLException("根据 resourceCode 和 businessIds 查询资源业务关联失败：" + e.getMessage());
        }
    }

    /**
     * 新增资源业务关联
     * 插入关联记录到 resource_business 表，返回生成的 id
     * @param entity 资源业务关联实体
     * @return 新生成的关联 ID
     */
    public Integer insert(ResourceBusinessEntity entity) throws SQLException {
        try {
            String sql = "INSERT INTO resource_business (resource_code, business_id, create_time, update_time, delete_flag) " +
                    "VALUES (?, ?, ?, ?, 0) RETURNING id";
            return jdbcTemplate.queryForObject(sql, Integer.class,
                    entity.getResourceCode(), entity.getBusinessId(),
                    entity.getCreateTime(), entity.getUpdateTime());
        } catch (Exception e) {
            logger.error("新增资源业务关联失败", e);
            throw new SQLException("新增资源业务关联失败：" + e.getMessage());
        }
    }

    /**
     * 批量新增资源业务关联
     * 批量插入关联记录到 resource_business 表
     * @param entities 资源业务关联实体列表
     */
    public void batchInsert(List<ResourceBusinessEntity> entities) throws SQLException {
        if (entities == null || entities.isEmpty()) {
            return;
        }
        try {
            String sql = "INSERT INTO resource_business (resource_code, business_id, create_time, update_time, delete_flag) " +
                    "VALUES (?, ?, ?, ?, 0)";
            logger.info("批量插入资源业务关联，数量：{}", entities.size());
            jdbcTemplate.batchUpdate(sql, new org.springframework.jdbc.core.BatchPreparedStatementSetter() {
                @Override
                public void setValues(java.sql.PreparedStatement ps, int i) throws SQLException {
                    ResourceBusinessEntity entity = entities.get(i);
                    ps.setString(1, entity.getResourceCode());
                    ps.setInt(2, entity.getBusinessId());
                    ps.setLong(3, entity.getCreateTime());
                    ps.setLong(4, entity.getUpdateTime());
                }
                @Override
                public int getBatchSize() {
                    return entities.size();
                }
            });
        } catch (Exception e) {
            logger.error("批量新增资源业务关联失败", e);
            throw new SQLException("批量新增资源业务关联失败：" + e.getMessage());
        }
    }

    /**
     * 逻辑删除资源的所有业务关联
     * 将 delete_flag 设置为 1，不真正删除数据
     * @param resourceCode 资源编码
     */
    public void deleteByResourceCode(String resourceCode) throws SQLException {
        try {
            String sql = "UPDATE resource_business SET delete_flag = 1, update_time = ? WHERE resource_code = ?";
            long now = System.currentTimeMillis() / 1000;
            jdbcTemplate.update(sql, now, resourceCode);
        } catch (Exception e) {
            logger.error("删除资源业务关联失败", e);
            throw new SQLException("删除资源业务关联失败：" + e.getMessage());
        }
    }

    /**
     * 逻辑删除资源业务关联（根据 ID）
     * 将 delete_flag 设置为 1，不真正删除数据
     * @param id 关联 ID
     */
    public void deleteById(Integer id) throws SQLException {
        try {
            String sql = "UPDATE resource_business SET delete_flag = 1, update_time = ? WHERE id = ?";
            long now = System.currentTimeMillis() / 1000;
            jdbcTemplate.update(sql, now, id);
        } catch (Exception e) {
            logger.error("删除资源业务关联失败", e);
            throw new SQLException("删除资源业务关联失败：" + e.getMessage());
        }
    }

    /**
     * 逻辑删除资源业务关联（根据业务ID)
     * 将 delete_flag 设置为 1，不真正删除数据
     * @param businessId 业务ID
     */
    public void deleteByBusinessId(Integer businessId) throws SQLException {
        try {
            String sql = "UPDATE resource_business SET delete_flag = 1, update_time = ? WHERE business_id = ?";
            long now = System.currentTimeMillis() / 1000;
            jdbcTemplate.update(sql, now, businessId);
        } catch (Exception e) {
            logger.error("逻辑删除资源业务关联（根据业务ID）失败", e);
            throw new SQLException("逻辑删除资源业务关联（根据业务ID）失败" + e.getMessage());
        }
    }

    /**
     * 批量查询已与指定业务分类关联的资源编码
     * @param resourceCodes 资源编码列表
     * @param businessIds 业务 ID 列表
     * @return 已关联的资源编码 Set
     */
    public java.util.Set<String> findLinkedResourceCodesBatch(List<String> resourceCodes, List<Integer> businessIds) throws SQLException {
        try {
            if (resourceCodes == null || resourceCodes.isEmpty() || businessIds == null || businessIds.isEmpty()) {
                return new java.util.HashSet<>();
            }
            
            StringBuilder sql = new StringBuilder();
            sql.append("SELECT DISTINCT resource_code FROM resource_business ");
            sql.append("WHERE resource_code IN (");
            for (int i = 0; i < resourceCodes.size(); i++) {
                sql.append("?");
                if (i < resourceCodes.size() - 1) {
                    sql.append(",");
                }
            }
            sql.append(") AND business_id IN (");
            for (int i = 0; i < businessIds.size(); i++) {
                sql.append("?");
                if (i < businessIds.size() - 1) {
                    sql.append(",");
                }
            }
            sql.append(") AND delete_flag = 0");
            
            List<Object> params = new ArrayList<>();
            params.addAll(resourceCodes);
            params.addAll(businessIds);
            
            List<String> result = jdbcTemplate.queryForList(sql.toString(), String.class, params.toArray());
            return new java.util.HashSet<>(result);
        } catch (Exception e) {
            logger.error("批量查询已关联资源编码失败", e);
            throw new SQLException("批量查询已关联资源编码失败：" + e.getMessage());
        }
    }

    /**
     * 分页查询资源业务关联列表
     * @param page 分页参数
     * @param resourceCode 资源编码（可选）
     * @return 资源业务关联列表
     */
    public List<ResourceBusinessEntity> getList(Page page, String resourceCode) throws SQLException {
        try {
            String sql = "SELECT rb.id, rb.resource_code, rb.business_id, rb.create_time, rb.update_time, rb.delete_flag, " +
                    "r.resource_name, r.api_remark " +
                    "FROM resource_business rb " +
                    "INNER JOIN resource r ON rb.resource_code = r.resource_code " +
                    "WHERE rb.delete_flag = 0 AND r.status = 1 AND r.delete_flag = 0 ";
            
            List<Object> params = new ArrayList<>();
            
            if (resourceCode != null && !resourceCode.trim().isEmpty()) {
                sql += " AND rb.resource_code = ?";
                params.add(resourceCode);
            }
            
            sql += " ORDER BY rb.create_time DESC";
            
            if (page != null) {
                int start = (page.getPageNo() - 1) * page.getPageItems();
                sql += " LIMIT " + page.getPageItems() + " OFFSET " + start;
            }
            
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ResourceBusinessEntity.class), params.toArray());
        } catch (Exception e) {
            logger.error("分页查询资源业务关联列表失败", e);
            throw new SQLException("分页查询资源业务关联列表失败：" + e.getMessage());
        }
    }

    /**
     * 查询资源业务关联总数
     * @param resourceCode 资源编码（可选）
     * @return 总数
     */
    public int getCount(String resourceCode) throws SQLException {
        try {
            String sql = "SELECT COUNT(*) FROM resource_business rb " +
                    "INNER JOIN resource r ON rb.resource_code = r.resource_code " +
                    "WHERE rb.delete_flag = 0 AND r.status = 1 AND r.delete_flag = 0";
            
            List<Object> params = new ArrayList<>();
            
            if (resourceCode != null && !resourceCode.trim().isEmpty()) {
                sql += " AND rb.resource_code = ?";
                params.add(resourceCode);
            }
            
            return jdbcTemplate.queryForObject(sql, Integer.class, params.toArray());
        } catch (Exception e) {
            logger.error("查询资源业务关联总数失败", e);
            throw new SQLException("查询资源业务关联总数失败：" + e.getMessage());
        }
    }
}
