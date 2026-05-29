package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import com.fiberhome.buquery.common.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;

/**
 * 资源字段元数据数据访问层
 * 负责 resource_field_metadata 表的增删改查操作
 * 核心功能：
 * 1. 创建字段元数据、查询字段详情
 * 2. 根据资源编码查询所有字段或可展示字段
 * 3. 更新和删除字段元数据
 * 4. upsert 操作：根据资源编码和字段名判断是新增还是更新
 * 
 * 业务说明：
 * 字段元数据表用于控制结果页表格的展示字段
 * 包含字段英文名、中文名、是否展示、展示顺序等信息
 * 第三方接口返回字段时会动态更新此表
 */
@Repository
public class ResourceFieldMetadataDao {

    private static final Logger logger = LoggerFactory.getLogger(ResourceFieldMetadataDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 字段元数据实体行映射器，将 ResultSet 转换为 ResourceFieldMetadataEntity */
    private final RowMapper<ResourceFieldMetadataEntity> rowMapper = (rs, rowNum) -> {
        ResourceFieldMetadataEntity entity = new ResourceFieldMetadataEntity();
        entity.setId(rs.getInt("id"));
        entity.setResourceCode(rs.getString("resource_code"));
        entity.setFieldNameEn(rs.getString("field_name_en"));
        entity.setFieldNameCn(rs.getString("field_name_cn"));
        String showFieldName = rs.getString("show_field_name");
        entity.setShowFieldName(showFieldName != null && !showFieldName.isEmpty() ? showFieldName : entity.getFieldNameCn());
        entity.setShowFieldEn(rs.getString("table_field_en"));
        entity.setFieldType(rs.getString("field_type"));
        entity.setFieldFormat(rs.getString("field_format"));
        entity.setFieldFormatFunction(rs.getString("field_format_function"));
        entity.setIsDisplay(rs.getInt("is_display"));
        entity.setDisplayOrder(rs.getInt("display_order"));
        entity.setCreateUser(rs.getString("create_user"));
        entity.setCreateTime(rs.getLong("create_time"));
        entity.setUpdateUser(rs.getString("update_user"));
        entity.setUpdateTime(rs.getObject("update_time") != null ? rs.getLong("update_time") : null);
        entity.setDeleteFlag(rs.getInt("delete_flag"));
        return entity;
    };

    /**
     * 创建字段元数据
     * 插入字段元数据记录到 resource_field_metadata 表，返回生成的 id
     * @param entity 字段元数据实体
     * @return 新生成的字段元数据 ID
     */
    public Integer create(ResourceFieldMetadataEntity entity) throws SQLException {
        String sql = "INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, " +
                "show_field_name, table_field_en, field_type, field_format, field_format_function, is_display, display_order, " +
                "create_user, create_time, delete_flag) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0) RETURNING id";
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, fieldNameEn={}, fieldNameCn={}, createUser={}",
                entity.getResourceCode(), entity.getFieldNameEn(), entity.getFieldNameCn(), entity.getCreateUser());
        return jdbcTemplate.queryForObject(sql, Integer.class,
                entity.getResourceCode(),
                entity.getFieldNameEn(),
                entity.getFieldNameCn(),
                entity.getShowFieldName(),
                entity.getShowFieldEn(),
                entity.getFieldType(),
                entity.getFieldFormat(),
                entity.getFieldFormatFunction(),
                entity.getIsDisplay() != null ? entity.getIsDisplay() : 1,
                entity.getDisplayOrder() != null ? entity.getDisplayOrder() : 0,
                entity.getCreateUser(),
                entity.getCreateTime());
    }

    /**
     * 根据 ID 查询字段元数据详情
     * 只查询未删除的记录（delete_flag=0）
     * @param id 字段元数据 ID
     * @return 字段元数据实体，找不到则返回 null
     */
    public ResourceFieldMetadataEntity getById(Integer id) throws SQLException {
        String sql = "SELECT id, resource_code, field_name_en, field_name_cn, show_field_name, " +
                "field_type, field_format, field_format_function, is_display, display_order, " +
                "create_user, create_time, update_user, update_time, delete_flag,table_field_en " +
                "FROM resource_field_metadata WHERE id = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数：id={}", id);
        return jdbcTemplate.queryForObject(sql, rowMapper, id);
    }

    /**
     * 根据资源编码查询所有字段元数据
     * 按 display_order 和 id 排序
     * @param resourceCode 资源编码
     * @return 字段元数据列表
     */
    public List<ResourceFieldMetadataEntity> getByResourceCode(String resourceCode) throws SQLException {
        String sql = "SELECT id, resource_code, field_name_en, field_name_cn, show_field_name, " +
                "field_type, field_format, field_format_function, is_display, display_order, " +
                "create_user, create_time, update_user, update_time, delete_flag " +
                "FROM resource_field_metadata WHERE resource_code = ? AND delete_flag = 0 ORDER BY display_order, id";
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}", resourceCode);
        return jdbcTemplate.query(sql, rowMapper, resourceCode);
    }

    /**
     * 分页查询字段元数据列表
     * @param page 分页参数
     * @param resourceCode 资源编码（可选）
     * @return 字段元数据列表
     */
    public List<ResourceFieldMetadataEntity> getList(Page page, String resourceCode) throws SQLException {
        String sql = "SELECT id, resource_code, field_name_en, field_name_cn, show_field_name, " +
                "field_type, field_format, field_format_function, is_display, display_order, " +
                "create_user, create_time, update_user, update_time, delete_flag,table_field_en " +
                "FROM resource_field_metadata WHERE delete_flag = 0";
        List<Object> params = new ArrayList<>();
        
        if (resourceCode != null && !resourceCode.isEmpty()) {
            sql += " AND resource_code = ?";
            params.add(resourceCode);
        }
        
        sql += " ORDER BY COALESCE(update_time, create_time) DESC, create_time DESC LIMIT ? OFFSET ?";
        params.add(page.getPageItems());
        params.add(page.getOffset());
        
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, pageNo={}, pageItems={}", resourceCode, page.getPageNo(), page.getPageItems());
        return jdbcTemplate.query(sql, rowMapper, params.toArray());
    }

    /**
     * 统计字段元数据总数
     * @param resourceCode 资源编码（可选）
     * @return 总数
     */
    public long getCount(String resourceCode) throws SQLException {
        String sql = "SELECT COUNT(*) FROM resource_field_metadata WHERE delete_flag = 0";
        List<Object> params = new ArrayList<>();
        
        if (resourceCode != null && !resourceCode.isEmpty()) {
            sql += " AND resource_code = ?";
            params.add(resourceCode);
        }
        
        Long count = jdbcTemplate.queryForObject(sql, Long.class, params.toArray());
        logger.info("统计字段元数据总数：{}", count);
        return count != null ? count : 0;
    }

    /**
     * 根据资源编码查询可展示的字段元数据
     * 只查询 is_display=1 的字段
     * @param resourceCode 资源编码
     * @return 可展示的字段元数据列表
     */
    public List<ResourceFieldMetadataEntity> getDisplayByResourceCode(String resourceCode) throws SQLException {
        String sql = "SELECT id, resource_code, field_name_en, field_name_cn, show_field_name, " +
                "field_type, field_format, field_format_function, is_display, display_order, " +
                "create_user, create_time, update_user, update_time, delete_flag,table_field_en " +
                "FROM resource_field_metadata WHERE resource_code = ? AND is_display = 1 AND delete_flag = 0 " +
                "ORDER BY display_order, id";
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}", resourceCode);
        return jdbcTemplate.query(sql, rowMapper, resourceCode);
    }



    /**
     * 更新字段元数据
     * @param entity 字段元数据实体
     */
    public void update(ResourceFieldMetadataEntity entity) throws SQLException {
        String sql = "UPDATE resource_field_metadata SET show_field_name = ?, table_field_en = ?, field_type = ?, " +
                "field_format = ?, field_format_function = ?, is_display = ?, display_order = ?, " +
                "update_time = ? WHERE id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数：showFieldName={}, showFieldEn={}, isDisplay={}, displayOrder={}, id={}",
                entity.getShowFieldName(), entity.getShowFieldEn(), entity.getIsDisplay(), entity.getDisplayOrder(), entity.getId());
        jdbcTemplate.update(sql,
                entity.getShowFieldName(),
                entity.getShowFieldEn(),
                entity.getFieldType(),
                entity.getFieldFormat(),
                entity.getFieldFormatFunction(),
                entity.getIsDisplay(),
                entity.getDisplayOrder(),
                now,
                entity.getId());
    }

    /**
     * 逻辑删除字段元数据（根据 ID）
     * 将 delete_flag 设置为 1，不真正删除数据
     * @param id 字段元数据 ID
     */
    public void delete(Integer id) throws SQLException {
        String sql = "UPDATE resource_field_metadata SET delete_flag = 1, update_time = ? WHERE id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数：id={}", id);
        jdbcTemplate.update(sql, now, id);
    }

    /**
     * 逻辑删除资源的所有字段元数据（根据资源编码）
     * 将 delete_flag 设置为 1，不真正删除数据
     * @param resourceCode 资源编码
     */
    public void deleteByResourceCode(String resourceCode) throws SQLException {
        String sql = "UPDATE resource_field_metadata SET delete_flag = 1, update_time = ? WHERE resource_code = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}", resourceCode);
        jdbcTemplate.update(sql, now, resourceCode);
    }
    
    /**
     * 根据资源编码和字段英文名删除字段元数据（逻辑删除）
     * @param resourceCode 资源编码
     * @param fieldNameEn 字段英文名
     */
    public void deleteByResourceCodeAndFieldNameEn(String resourceCode, String fieldNameEn) throws SQLException {
        String sql = "UPDATE resource_field_metadata SET delete_flag = 1, update_time = ? WHERE resource_code = ? AND field_name_en = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, fieldNameEn={}", resourceCode, fieldNameEn);
        jdbcTemplate.update(sql, now, resourceCode, fieldNameEn);
    }

    public void deleteByFieldNameCn(String fieldNameCn) throws SQLException {
        String sql = "UPDATE resource_field_metadata SET delete_flag = 1, update_time = ? WHERE field_name_cn = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数：fieldNameCn={}", fieldNameCn);
        jdbcTemplate.update(sql, now, fieldNameCn);
    }

    /**
     * 根据资源编码和字段英文名查询字段元数据
     * @param resourceCode 资源编码
     * @param fieldNameEn 字段英文名
     * @return 字段元数据实体，找不到则返回 null
     */
    public ResourceFieldMetadataEntity getByResourceCodeAndFieldName(String resourceCode, String fieldNameEn) throws SQLException {
        String sql = "SELECT id, resource_code, field_name_en, field_name_cn, show_field_name, " +
                "field_type, field_format, field_format_function, is_display, display_order, " +
                "create_user, create_time, update_user, update_time, delete_flag " +
                "FROM resource_field_metadata WHERE resource_code = ? AND field_name_en = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, fieldNameEn={}", resourceCode, fieldNameEn);
        List<ResourceFieldMetadataEntity> list = jdbcTemplate.query(sql, rowMapper, resourceCode, fieldNameEn);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * 批量插入或更新字段元数据
     * 利用唯一索引 idx_resource_field_name，如果冲突则更新
     * @param entities 字段元数据实体列表
     */
    public void batchUpsert(List<ResourceFieldMetadataEntity> entities) throws SQLException {
        if (entities == null || entities.isEmpty()) {
            return;
        }
        
        long now = System.currentTimeMillis() / 1000;
        String sql = "INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, " +
                "field_type, field_format, field_format_function, is_display, display_order, " +
                "create_user, create_time, update_time, delete_flag,table_field_en) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0,?) " +
                "ON CONFLICT (resource_code, field_name_en) DO UPDATE SET " +
                "field_name_cn = ?, show_field_name = ?, field_type = ?, field_format = ?, " +
                "field_format_function = ?, is_display = ?, display_order = ?, " +
                "update_time = ?, delete_flag = 0,table_field_en=?";
        logger.info("批量 UPSERT 元数据，数量：{}", entities.size());
        
        jdbcTemplate.batchUpdate(sql, new org.springframework.jdbc.core.BatchPreparedStatementSetter() {
            @Override
            public void setValues(java.sql.PreparedStatement ps, int i) throws java.sql.SQLException {
                ResourceFieldMetadataEntity entity = entities.get(i);
                int index = 1;
                // INSERT 部分的参数
                ps.setString(index++, entity.getResourceCode());
                ps.setString(index++, entity.getFieldNameEn());
                ps.setString(index++, entity.getFieldNameCn());
                ps.setString(index++, entity.getShowFieldName());
                ps.setString(index++, entity.getFieldType());
                ps.setString(index++, entity.getFieldFormat());
                ps.setString(index++, entity.getFieldFormatFunction());
                ps.setInt(index++, entity.getIsDisplay() != null ? entity.getIsDisplay() : 1);
                ps.setInt(index++, entity.getDisplayOrder() != null ? entity.getDisplayOrder() : 0);
                ps.setString(index++, entity.getCreateUser());
                ps.setLong(index++, entity.getCreateTime());
                ps.setLong(index++, now);
                ps.setString(index++, entity.getShowFieldEn());
                // ON CONFLICT 部分的参数
                ps.setString(index++, entity.getFieldNameCn());
                ps.setString(index++, entity.getShowFieldName());
                ps.setString(index++, entity.getFieldType());
                ps.setString(index++, entity.getFieldFormat());
                ps.setString(index++, entity.getFieldFormatFunction());
                ps.setInt(index++, entity.getIsDisplay() != null ? entity.getIsDisplay() : 1);
                ps.setInt(index++, entity.getDisplayOrder() != null ? entity.getDisplayOrder() : 0);
                ps.setLong(index++, now);
                ps.setString(index++, entity.getShowFieldEn());
            }
            
            @Override
            public int getBatchSize() {
                return entities.size();
            }
        });
        
        logger.info("批量 UPSERT 元数据完成");
    }
    
    /**
     * 插入或更新字段元数据
     * 利用唯一索引 idx_resource_field_name，如果冲突则更新
     * @param entity 字段元数据实体
     */
    public void upsert(ResourceFieldMetadataEntity entity) throws SQLException {
        long now = System.currentTimeMillis() / 1000;
        String sql = "INSERT INTO resource_field_metadata (resource_code, field_name_en, field_name_cn, show_field_name, " +
                "field_type, field_format, field_format_function, is_display, display_order, " +
                "create_user, create_time, update_time, delete_flag) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0) " +
                "ON CONFLICT (resource_code, field_name_en) DO UPDATE SET " +
                "field_name_cn = ?, show_field_name = ?, field_type = ?, field_format = ?, " +
                "field_format_function = ?, is_display = ?, display_order = ?, " +
                "update_time = ?, delete_flag = 0";
        
        logger.info("SQL: {}", sql);
        logger.info("参数：resourceCode={}, fieldNameEn={}, fieldNameCn={}", 
                entity.getResourceCode(), entity.getFieldNameEn(), entity.getFieldNameCn());
        
        jdbcTemplate.update(sql,
                entity.getResourceCode(),
                entity.getFieldNameEn(),
                entity.getFieldNameCn(),
                entity.getShowFieldName(),
                entity.getFieldType(),
                entity.getFieldFormat(),
                entity.getFieldFormatFunction(),
                entity.getIsDisplay() != null ? entity.getIsDisplay() : 1,
                entity.getDisplayOrder() != null ? entity.getDisplayOrder() : 0,
                entity.getCreateUser(),
                entity.getCreateTime(),
                now,
                // ON CONFLICT 部分的参数
                entity.getFieldNameCn(),
                entity.getShowFieldName(),
                entity.getFieldType(),
                entity.getFieldFormat(),
                entity.getFieldFormatFunction(),
                entity.getIsDisplay() != null ? entity.getIsDisplay() : 1,
                entity.getDisplayOrder() != null ? entity.getDisplayOrder() : 0,
                now);
    }
}
