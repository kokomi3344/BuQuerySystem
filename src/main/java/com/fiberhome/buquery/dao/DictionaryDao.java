package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.entity.DictionaryEntity;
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
 * 字典数据访问层
 * 负责dictionary表的增删改查操作
 * 核心功能：
 * 1. 创建字典项、查询字典详情
 * 2. 按类型查询字典列表
 * 3. 根据类型和编码获取字典名称
 * 4. 更新和删除字典项
 * 
 * 业务说明：
 * 字典表用于存储系统中的枚举值和状态码，如任务状态、资源状态等
 * 通过type区分不同字典类型，code为字典值，name为显示名称
 */
@Repository
public class DictionaryDao {

    private static final Logger logger = LoggerFactory.getLogger(DictionaryDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /** 字典实体行映射器，将ResultSet转换为DictionaryEntity */
    private final RowMapper<DictionaryEntity> rowMapper = (rs, rowNum) -> {
        DictionaryEntity entity = new DictionaryEntity();
        entity.setId(rs.getInt("id"));
        entity.setType(rs.getString("type"));
        entity.setCode(rs.getString("code"));
        entity.setName(rs.getString("name"));
        entity.setRemark(rs.getString("remark"));
        entity.setSortOrder(rs.getInt("sort_order"));
        entity.setCreateUser(rs.getString("create_user"));
        entity.setCreateTime(rs.getLong("create_time"));
        entity.setUpdateUser(rs.getString("update_user"));
        entity.setUpdateTime(rs.getObject("update_time") != null ? rs.getLong("update_time") : null);
        entity.setDeleteFlag(rs.getInt("delete_flag"));
        return entity;
    };

    /**
     * 创建字典项
     * 插入字典记录到dictionary表，返回生成的id
     * @param entity 字典实体
     * @return 新生成的字典ID
     */
    public Integer create(DictionaryEntity entity) throws SQLException {
        String sql = "INSERT INTO dictionary (type, code, name, sort_order, create_user, create_time, delete_flag) " +
                "VALUES (?, ?, ?, ?, ?, ?, 0) RETURNING id";
        logger.info("SQL: {}", sql);
        logger.info("参数: type={}, code={}, name={}, createUser={}",
                entity.getType(), entity.getCode(), entity.getName(), entity.getCreateUser());
        return jdbcTemplate.queryForObject(sql, Integer.class,
                entity.getType(),
                entity.getCode(),
                entity.getName(),
                entity.getSortOrder(),
                entity.getCreateUser(),
                entity.getCreateTime());
    }

    /**
     * 根据ID查询字典详情
     * 只查询未删除的记录（delete_flag=0）
     * @param id 字典ID
     * @return 字典实体，找不到则返回null
     */
    public DictionaryEntity getById(Integer id) throws SQLException {
        String sql = "SELECT id, type, code, name, remark, sort_order, create_user, create_time, " +
                "update_user, update_time, delete_flag FROM dictionary WHERE id = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: id={}", id);
        return jdbcTemplate.queryForObject(sql, rowMapper, id);
    }

    /**
     * 查询字典列表
     * 支持按类型筛选，按sort_order和id排序
     * @param type 字典类型（可选）
     * @return 字典列表
     */
    public List<DictionaryEntity> getDictionaryList(String type) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, type, code, name, remark, sort_order, create_user, create_time, " +
                "update_user, update_time, delete_flag FROM dictionary WHERE delete_flag = 0");
        if (type != null && !type.isEmpty()) {
            sql.append(" AND type = ?");
        }
        sql.append(" ORDER BY id");
        logger.info("SQL: {}", sql.toString());
        if (type != null && !type.isEmpty()) {
            logger.info("参数: type={}", type);
            return jdbcTemplate.query(sql.toString(), rowMapper, type);
        } else {
            return jdbcTemplate.query(sql.toString(), rowMapper);
        }
    }

    /**
     * 分页查询字典列表
     * @param page 分页参数
     * @param type 字典类型（可选）
     * @return 字典列表
     */
    public List<DictionaryEntity> getList(Page page, String keyword) throws SQLException {
        String sql = "SELECT id, type, code, name, remark, sort_order, create_user, create_time, " +
                "update_user, update_time, delete_flag FROM dictionary WHERE delete_flag = 0";
        List<Object> params = new ArrayList<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            sql += " AND (type LIKE ? OR code LIKE ? OR name LIKE ?)";
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        
        sql += " ORDER BY COALESCE(update_time, create_time) DESC, create_time DESC LIMIT ? OFFSET ?";
        params.add(page.getPageItems());
        params.add(page.getOffset());
        
        logger.info("SQL: {}", sql);
        logger.info("参数：keyword={}, pageNo={}, pageItems={}", keyword, page.getPageNo(), page.getPageItems());
        return jdbcTemplate.query(sql, rowMapper, params.toArray());
    }

    /**
     * 统计字典总数
     * @param keyword 关键词（可选）
     * @return 总数
     */
    public long getCount(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dictionary WHERE delete_flag = 0";
        List<Object> params = new ArrayList<>();
        
        if (keyword != null && !keyword.isEmpty()) {
            sql += " AND (type LIKE ? OR code LIKE ? OR name LIKE ?)";
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
            params.add("%" + keyword + "%");
        }
        
        Long count = jdbcTemplate.queryForObject(sql, Long.class, params.toArray());
        logger.info("统计字典总数：{}", count);
        return count != null ? count : 0;
    }

    /**
     * 根据类型和编码查询字典
     * @param type 字典类型
     * @param code 字典编码
     * @return 字典实体，找不到则返回null
     */
    public DictionaryEntity getDictionaryByTypeAndCode(String type, String code) throws SQLException {
        String sql = "SELECT id, type, code, name, sort_order, create_user, create_time, " +
                "update_user, update_time, delete_flag FROM dictionary WHERE type = ? AND code = ? AND delete_flag = 0";
        logger.info("SQL: {}", sql);
        logger.info("参数: type={}, code={}", type, code);
        return jdbcTemplate.queryForObject(sql, rowMapper, type, code);
    }

    /**
     * 根据类型和编码获取字典显示名称
     * 如果找不到，返回code本身
     * @param type 字典类型
     * @param code 字典编码
     * @return 字典显示名称
     */
    public String getDictionaryName(String type, String code) {
        try {
            String sql = "SELECT name FROM dictionary WHERE type = ? AND code = ? AND delete_flag = 0";
            return jdbcTemplate.queryForObject(sql, String.class, type, code);
        } catch (Exception e) {
            logger.warn("获取字典名称失败: type={}, code={}", type, code);
            return code;
        }
    }

    /**
     * 更新字典项
     * @param entity 字典实体
     */
    public void update(DictionaryEntity entity) throws SQLException {
        String sql = "UPDATE dictionary SET type = ?, code = ?, name = ?, sort_order = ?, update_time = ? WHERE id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: type={}, code={}, name={}, id={}",
                entity.getType(), entity.getCode(), entity.getName(), entity.getId());
        jdbcTemplate.update(sql,
                entity.getType(),
                entity.getCode(),
                entity.getName(),
                entity.getSortOrder(),
                now,
                entity.getId());
    }

    /**
     * 逻辑删除字典项
     * 将delete_flag设置为1，不真正删除数据
     * @param id 字典ID
     */
    public void delete(Integer id) throws SQLException {
        String sql = "UPDATE dictionary SET delete_flag = 1, update_time = ? WHERE id = ?";
        long now = System.currentTimeMillis() / 1000;
        logger.info("SQL: {}", sql);
        logger.info("参数: id={}", id);
        jdbcTemplate.update(sql, now, id);
    }
}
