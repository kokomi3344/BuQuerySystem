package com.fiberhome.buquery.dao;

import com.fiberhome.buquery.common.Page;
import com.fiberhome.buquery.entity.BusinessEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 业务分类数据访问层
 * 负责 business 表的增删改查操作
 * 核心功能：
 * 1. 查询一级、二级、三级业务分类
 * 2. 创建、更新、删除业务分类
 * 
 * 业务说明：
 * 业务分类采用三级树形结构：一级分类 -> 二级分类 -> 三级分类
 * 用于组织和管理资源，用户可以按业务分类浏览和选择资源
 */
@Repository
public class BusinessDao {
    private static final Logger logger = LoggerFactory.getLogger(BusinessDao.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 查询所有一级业务分类
     * 按 business_first 去重，确保唯一性
     * 其他字段取最大值作为补充
     * @return 一级业务分类列表
     */
    public List<BusinessEntity> findFirstLevel() throws SQLException {
        try {
            String sql = "SELECT business_first, " +
                    "MAX(business_first_name) as business_first_name, " +
                    "MAX(business_first_description) as business_first_description, " +
                    "MAX(business_first_image) as business_first_image " +
                    "FROM business WHERE delete_flag = 0 " +
                    "GROUP BY business_first " +
                    "ORDER BY business_first";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BusinessEntity.class));
        } catch (Exception e) {
            logger.error("查询业务一级分类失败", e);
            throw new SQLException("查询业务一级分类失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询所有业务分类（删除状态为 0）
     * 用于构建树形结构
     * @return 所有业务分类列表
     */
    public List<BusinessEntity> findAll() throws SQLException {
        try {
            String sql = "SELECT business_id, business_first, business_first_name, business_first_description, business_first_image, business_first_sort, " +
                    "business_second, business_second_name, business_second_description, business_second_image, business_second_sort, business_second_batch_bool, " +
                    "business_third, business_third_name, business_third_description, business_third_sort " +
                    "FROM business WHERE delete_flag = 0 " +
                    "ORDER BY business_first, business_second, business_third";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BusinessEntity.class));
        } catch (Exception e) {
            logger.error("查询所有业务分类失败", e);
            throw new SQLException("查询所有业务分类失败：" + e.getMessage());
        }
    }

    /**
     * 根据一级分类查询二级业务分类
     * @param businessFirst 一级分类编码
     * @return 二级业务分类列表
     */
    public List<BusinessEntity> findSecondLevel(String businessFirst) throws SQLException {
        try {
            String sql = "SELECT t.business_second, t.business_second_name, t.business_second_description, " +
                    "t.business_second_image, t.business_second_sort, t.business_second_batch_bool " +
                    "FROM ( " +
                    "    SELECT business_second, MAX(update_time) as max_time, MAX(business_id) as max_id " +
                    "    FROM business " +
                    "    WHERE business_first = ? AND delete_flag = 0 AND business_second IS NOT NULL " +
                    "    GROUP BY business_second " +
                    ") t1 " +
                    "JOIN business t ON t.business_second = t1.business_second " +
                    "    AND t.update_time = (SELECT MAX(update_time) FROM business WHERE business_second = t.business_second AND business_first = ? AND delete_flag = 0) " +
                    "    AND t.business_id = (SELECT MAX(business_id) FROM business WHERE business_second = t.business_second AND update_time = t1.max_time AND delete_flag = 0) " +
                    "ORDER BY t.business_second_sort";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BusinessEntity.class), businessFirst, businessFirst);
        } catch (Exception e) {
            logger.error("查询业务二级分类失败", e);
            throw new SQLException("查询业务二级分类失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询所有去重后的二级业务分类
     * @return 二级业务分类列表
     */
    public List<BusinessEntity> findAllDistinctSecondLevel() throws SQLException {
        try {
            String sql = "SELECT t.business_second, t.business_second_name, t.business_second_description, " +
                    "t.business_second_image, t.business_second_sort, t.business_second_batch_bool " +
                    "FROM ( " +
                    "    SELECT business_second, MAX(update_time) as max_time, MAX(business_id) as max_id " +
                    "    FROM business " +
                    "    WHERE delete_flag = 0 AND business_second IS NOT NULL AND business_second_name IS NOT NULL " +
                    "        AND business_second != '' AND business_second_name != '' " +
                    "    GROUP BY business_second " +
                    ") t1 " +
                    "JOIN business t ON t.business_second = t1.business_second " +
                    "    AND t.update_time = (SELECT MAX(update_time) FROM business WHERE business_second = t.business_second AND delete_flag = 0) " +
                    "    AND t.business_id = (SELECT MAX(business_id) FROM business WHERE business_second = t.business_second AND update_time = t1.max_time AND delete_flag = 0) " +
                    "ORDER BY t.business_second_sort";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BusinessEntity.class));
        } catch (Exception e) {
            logger.error("查询所有二级分类失败", e);
            throw new SQLException("查询所有二级分类失败：" + e.getMessage());
        }
    }

    /**
     * 根据一级和二级分类查询三级业务分类
     * @param businessFirst 一级分类编码
     * @param businessSecond 二级分类编码
     * @return 三级业务分类列表
     */
    public List<BusinessEntity> findThirdLevel(String businessFirst, String businessSecond) throws SQLException {
        try {
            String sql = "SELECT business_id, business_third, business_third_name, business_third_sort " +
                    "FROM business WHERE business_first = ? AND business_second = ? AND delete_flag = 0 " +
                    "ORDER BY business_third_sort";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BusinessEntity.class), businessFirst, businessSecond);
        } catch (Exception e) {
            logger.error("查询业务三级分类失败", e);
            throw new SQLException("查询业务三级分类失败：" + e.getMessage());
        }
    }
    
    /**
     * 查询所有去重后的三级业务分类
     * @return 三级业务分类列表
     */
    public List<BusinessEntity> findAllDistinctThirdLevel() throws SQLException {
        try {
            String sql = "SELECT DISTINCT business_third, business_third_name, business_third_sort " +
                    "FROM business WHERE delete_flag = 0 AND business_third IS NOT NULL AND business_third_name IS NOT NULL " +
                    "AND business_third != '' AND business_third_name != '' ORDER BY business_third_sort";
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BusinessEntity.class));
        } catch (Exception e) {
            logger.error("查询所有三级分类失败", e);
            throw new SQLException("查询所有三级分类失败：" + e.getMessage());
        }
    }
    
    /**
     * 分页查询业务分类列表
     * @param page 分页参数
     * @param keyword 搜索关键字（可选）
     * @param businessFirst 一级分类（可选）
     * @param businessSecond 二级分类（可选）
     * @param businessThird 三级分类（可选）
     * @return 业务分类列表
     */
    public List<BusinessEntity> getList(Page page, String keyword, String businessFirst, String businessSecond, String businessThird) throws SQLException {
        try {
            String sql = "SELECT business_id, business_first, business_first_name, business_first_description, business_first_image, business_first_sort, " +
                    "business_second, business_second_name, business_second_description, business_second_image, business_second_sort, business_second_batch_bool, " +
                    "business_third, business_third_name, business_third_description, business_third_sort, " +
                    "create_time, update_time, delete_flag " +
                    "FROM business WHERE delete_flag = 0";
            List<Object> params = new ArrayList<>();
            
            if (keyword != null && !keyword.isEmpty()) {
                sql += " AND (business_first_name LIKE ? OR business_second_name LIKE ? OR business_third_name LIKE ?)";
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
            }
            
            if (businessFirst != null && !businessFirst.isEmpty()) {
                sql += " AND business_first = ?";
                params.add(businessFirst);
            }
            
            if (businessSecond != null && !businessSecond.isEmpty()) {
                sql += " AND business_second = ?";
                params.add(businessSecond);
            }
            
            if (businessThird != null && !businessThird.isEmpty()) {
                sql += " AND business_third = ?";
                params.add(businessThird);
            }
            
            sql += " ORDER BY CASE WHEN update_time IS NULL THEN 0 ELSE 1 END, " +
                   "update_time DESC, " +
                   "create_time DESC, " +
                   "business_id " +
                   "LIMIT ? OFFSET ?";
            params.add(page.getPageItems());
            params.add((page.getPageNo() - 1) * page.getPageItems());
            
            logger.info("SQL: {}", sql);
            logger.info("参数：keyword={}, businessFirst={}, businessSecond={}, businessThird={}, pageNo={}, pageItems={}", 
                keyword, businessFirst, businessSecond, businessThird, page.getPageNo(), page.getPageItems());
            return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(BusinessEntity.class), params.toArray());
        } catch (Exception e) {
            logger.error("分页查询业务分类列表失败", e);
            throw new SQLException("分页查询业务分类列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 统计业务分类总数
     * @param keyword 搜索关键字（可选）
     * @param businessFirst 一级分类（可选）
     * @param businessSecond 二级分类（可选）
     * @param businessThird 三级分类（可选）
     * @return 业务分类总数
     */
    public int getCount(String keyword, String businessFirst, String businessSecond, String businessThird) throws SQLException {
        try {
            String sql = "SELECT COUNT(*) FROM business WHERE delete_flag = 0";
            List<Object> params = new ArrayList<>();
            
            if (keyword != null && !keyword.isEmpty()) {
                sql += " AND (business_first_name LIKE ? OR business_second_name LIKE ? OR business_third_name LIKE ?)";
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
                params.add("%" + keyword + "%");
            }
            
            if (businessFirst != null && !businessFirst.isEmpty()) {
                sql += " AND business_first = ?";
                params.add(businessFirst);
            }
            
            if (businessSecond != null && !businessSecond.isEmpty()) {
                sql += " AND business_second = ?";
                params.add(businessSecond);
            }
            
            if (businessThird != null && !businessThird.isEmpty()) {
                sql += " AND business_third = ?";
                params.add(businessThird);
            }
            
            return jdbcTemplate.queryForObject(sql, Integer.class, params.toArray());
        } catch (Exception e) {
            logger.error("统计业务分类总数失败", e);
            throw new SQLException("统计业务分类总数失败：" + e.getMessage());
        }
    }

    /**
     * 创建或更新业务分类（使用 ON CONFLICT 实现 upsert）
     * 如果 business_first, business_second, business_third 组合已存在则更新，否则插入
     * @param entity 业务分类实体
     * @return 
     */
    public void create(BusinessEntity entity) throws SQLException {
        try {
            String sql = "INSERT INTO business (" +
                    "business_first, business_first_name, business_first_description, business_first_image, business_first_sort, " +
                    "business_second, business_second_name, business_second_description, business_second_image, business_second_sort, business_second_batch_bool, " +
                    "business_third, business_third_name, business_third_description, business_third_sort, " +
                    "create_time, update_time, delete_flag) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0) " +
                    "ON CONFLICT (business_first, business_second, business_third) " +
                    "DO UPDATE SET " +
                    "business_first_name = EXCLUDED.business_first_name, " +
                    "business_first_description = EXCLUDED.business_first_description, " +
                    "business_first_image = EXCLUDED.business_first_image, " +
                    "business_first_sort = EXCLUDED.business_first_sort, " +
                    "business_second_name = EXCLUDED.business_second_name, " +
                    "business_second_description = EXCLUDED.business_second_description, " +
                    "business_second_image = EXCLUDED.business_second_image, " +
                    "business_second_sort = EXCLUDED.business_second_sort, " +
                    "business_second_batch_bool = EXCLUDED.business_second_batch_bool, " +
                    "business_third_name = EXCLUDED.business_third_name, " +
                    "business_third_description = EXCLUDED.business_third_description, " +
                    "business_third_sort = EXCLUDED.business_third_sort, " +
                    "update_time = EXCLUDED.update_time, " +
                    "delete_flag = 0";
            logger.info("SQL: {}", sql);
            jdbcTemplate.update(sql,
                    entity.getBusinessFirst(),
                    entity.getBusinessFirstName(),
                    entity.getBusinessFirstDescription(),
                    entity.getBusinessFirstImage(),
                    entity.getBusinessFirstSort(),
                    entity.getBusinessSecond(),
                    entity.getBusinessSecondName(),
                    entity.getBusinessSecondDescription(),
                    entity.getBusinessSecondImage(),
                    entity.getBusinessSecondSort(),
                    entity.getBusinessSecondBatchBool(),
                    entity.getBusinessThird(),
                    entity.getBusinessThirdName(),
                    entity.getBusinessThirdDescription(),
                    entity.getBusinessThirdSort(),
                    entity.getCreateTime(),
                    entity.getUpdateTime());
        } catch (Exception e) {
            logger.error("创建或更新业务分类失败", e);
            throw new SQLException("创建或更新业务分类失败：" + e.getMessage());
        }
    }

    /**
     * 批量创建或更新业务分类
     * 使用 ON CONFLICT 批量插入或更新
     * @param entities 业务分类实体列表
     * @return 
     */
    public void createBatch(List<BusinessEntity> entities) throws SQLException {
        if (entities == null || entities.isEmpty()) {
            return;
        }
        
        try {
            // 先去重：使用 Map 存储，key 为 business_first+business_second+business_third 组合
            Map<String, BusinessEntity> uniqueMap = new java.util.HashMap<>();
            for (BusinessEntity entity : entities) {
                String key = (entity.getBusinessFirst() != null ? entity.getBusinessFirst() : "") +
                             "|" + (entity.getBusinessSecond() != null ? entity.getBusinessSecond() : "") +
                             "|" + (entity.getBusinessThird() != null ? entity.getBusinessThird() : "");
                // 如果已存在，保留最后一个（后面的会覆盖前面的）
                uniqueMap.put(key, entity);
            }
            
            List<BusinessEntity> uniqueList = new java.util.ArrayList<>(uniqueMap.values());
            
            // 构建批量 SQL，使用 unnest 函数展开数组
            StringBuilder sqlBuilder = new StringBuilder();
            sqlBuilder.append("INSERT INTO business (");
            sqlBuilder.append("business_first, business_first_name, business_first_description, business_first_image, business_first_sort, ");
            sqlBuilder.append("business_second, business_second_name, business_second_description, business_second_image, business_second_sort, business_second_batch_bool, ");
            sqlBuilder.append("business_third, business_third_name, business_third_description, business_third_sort, ");
            sqlBuilder.append("create_time, update_time, delete_flag) ");
            sqlBuilder.append("SELECT ");
            sqlBuilder.append("unnest(?::text[]) as business_first, ");
            sqlBuilder.append("unnest(?::text[]) as business_first_name, ");
            sqlBuilder.append("unnest(?::text[]) as business_first_description, ");
            sqlBuilder.append("unnest(?::text[]) as business_first_image, ");
            sqlBuilder.append("unnest(?::int[]) as business_first_sort, ");
            sqlBuilder.append("unnest(?::text[]) as business_second, ");
            sqlBuilder.append("unnest(?::text[]) as business_second_name, ");
            sqlBuilder.append("unnest(?::text[]) as business_second_description, ");
            sqlBuilder.append("unnest(?::text[]) as business_second_image, ");
            sqlBuilder.append("unnest(?::int[]) as business_second_sort, ");
            sqlBuilder.append("unnest(?::int[]) as business_second_batch_bool, ");
            sqlBuilder.append("unnest(?::text[]) as business_third, ");
            sqlBuilder.append("unnest(?::text[]) as business_third_name, ");
            sqlBuilder.append("unnest(?::text[]) as business_third_description, ");
            sqlBuilder.append("unnest(?::int[]) as business_third_sort, ");
            sqlBuilder.append("unnest(?::bigint[]) as create_time, ");
            sqlBuilder.append("unnest(?::bigint[]) as update_time, ");
            sqlBuilder.append("unnest(?::int[]) as delete_flag ");
            sqlBuilder.append("ON CONFLICT (business_first, business_second, business_third) ");
            sqlBuilder.append("DO UPDATE SET ");
            sqlBuilder.append("business_first_name = EXCLUDED.business_first_name, ");
            sqlBuilder.append("business_first_description = EXCLUDED.business_first_description, ");
            sqlBuilder.append("business_first_image = EXCLUDED.business_first_image, ");
            sqlBuilder.append("business_first_sort = EXCLUDED.business_first_sort, ");
            sqlBuilder.append("business_second_name = EXCLUDED.business_second_name, ");
            sqlBuilder.append("business_second_description = EXCLUDED.business_second_description, ");
            sqlBuilder.append("business_second_image = EXCLUDED.business_second_image, ");
            sqlBuilder.append("business_second_sort = EXCLUDED.business_second_sort, ");
            sqlBuilder.append("business_second_batch_bool = EXCLUDED.business_second_batch_bool, ");
            sqlBuilder.append("business_third_name = EXCLUDED.business_third_name, ");
            sqlBuilder.append("business_third_description = EXCLUDED.business_third_description, ");
            sqlBuilder.append("business_third_sort = EXCLUDED.business_third_sort, ");
            sqlBuilder.append("update_time = EXCLUDED.update_time, ");
            sqlBuilder.append("delete_flag = 0");
            
            String sql = sqlBuilder.toString();
            logger.info("批量 SQL: {}", sql);
            
            // 准备参数数组
            int size = uniqueList.size();
            String[] businessFirstArr = new String[size];
            String[] businessFirstNameArr = new String[size];
            String[] businessFirstDescArr = new String[size];
            String[] businessFirstImageArr = new String[size];
            Integer[] businessFirstSortArr = new Integer[size];
            String[] businessSecondArr = new String[size];
            String[] businessSecondNameArr = new String[size];
            String[] businessSecondDescArr = new String[size];
            String[] businessSecondImageArr = new String[size];
            Integer[] businessSecondSortArr = new Integer[size];
            Integer[] businessSecondBatchBoolArr = new Integer[size];
            String[] businessThirdArr = new String[size];
            String[] businessThirdNameArr = new String[size];
            String[] businessThirdDescArr = new String[size];
            Integer[] businessThirdSortArr = new Integer[size];
            Long[] createTimeArr = new Long[size];
            Long[] updateTimeArr = new Long[size];
            Integer[] deleteFlagArr = new Integer[size];
            
            for (int i = 0; i < size; i++) {
                BusinessEntity entity = uniqueList.get(i);
                businessFirstArr[i] = entity.getBusinessFirst();
                businessFirstNameArr[i] = entity.getBusinessFirstName();
                businessFirstDescArr[i] = entity.getBusinessFirstDescription();
                businessFirstImageArr[i] = entity.getBusinessFirstImage();
                businessFirstSortArr[i] = entity.getBusinessFirstSort() != null ? entity.getBusinessFirstSort() : 0;
                businessSecondArr[i] = entity.getBusinessSecond();
                businessSecondNameArr[i] = entity.getBusinessSecondName();
                businessSecondDescArr[i] = entity.getBusinessSecondDescription();
                businessSecondImageArr[i] = entity.getBusinessSecondImage();
                businessSecondSortArr[i] = entity.getBusinessSecondSort() != null ? entity.getBusinessSecondSort() : 0;
                businessSecondBatchBoolArr[i] = entity.getBusinessSecondBatchBool() != null ? entity.getBusinessSecondBatchBool() : 0;
                businessThirdArr[i] = entity.getBusinessThird();
                businessThirdNameArr[i] = entity.getBusinessThirdName();
                businessThirdDescArr[i] = entity.getBusinessThirdDescription();
                businessThirdSortArr[i] = entity.getBusinessThirdSort() != null ? entity.getBusinessThirdSort() : 0;
                createTimeArr[i] = entity.getCreateTime();
                updateTimeArr[i] = entity.getUpdateTime();
                deleteFlagArr[i] = 0;
            }
            
            // 使用 Connection 创建 SQL Array 对象
            java.sql.Connection conn = jdbcTemplate.getDataSource().getConnection();
            try {
                jdbcTemplate.update(sql,
                        conn.createArrayOf("text", businessFirstArr),
                        conn.createArrayOf("text", businessFirstNameArr),
                        conn.createArrayOf("text", businessFirstDescArr),
                        conn.createArrayOf("text", businessFirstImageArr),
                        conn.createArrayOf("int4", businessFirstSortArr),
                        conn.createArrayOf("text", businessSecondArr),
                        conn.createArrayOf("text", businessSecondNameArr),
                        conn.createArrayOf("text", businessSecondDescArr),
                        conn.createArrayOf("text", businessSecondImageArr),
                        conn.createArrayOf("int4", businessSecondSortArr),
                        conn.createArrayOf("int4", businessSecondBatchBoolArr),
                        conn.createArrayOf("text", businessThirdArr),
                        conn.createArrayOf("text", businessThirdNameArr),
                        conn.createArrayOf("text", businessThirdDescArr),
                        conn.createArrayOf("int4", businessThirdSortArr),
                        conn.createArrayOf("int8", createTimeArr),
                        conn.createArrayOf("int8", updateTimeArr),
                        conn.createArrayOf("int4", deleteFlagArr));
            } finally {
                conn.close();
            }
        } catch (Exception e) {
            logger.error("批量创建或更新业务分类失败", e);
            throw new SQLException("批量创建或更新业务分类失败：" + e.getMessage());
        }
    }

    /**
     * 更新业务分类
     * @param entity 业务分类实体
     */
    public void update(BusinessEntity entity) throws SQLException {
        try {
            String sql = "UPDATE business SET " +
                    "business_first = ?, business_first_name = ?, business_first_description = ?, business_first_image = ?, business_first_sort = ?, " +
                    "business_second = ?, business_second_name = ?, business_second_description = ?, business_second_image = ?, business_second_sort = ?, business_second_batch_bool = ?, " +
                    "business_third = ?, business_third_name = ?, business_third_description = ?, business_third_sort = ?, " +
                    "update_time = ? WHERE business_id = ?";
            logger.info("SQL: {}", sql);
            jdbcTemplate.update(sql,
                    entity.getBusinessFirst(),
                    entity.getBusinessFirstName(),
                    entity.getBusinessFirstDescription(),
                    entity.getBusinessFirstImage(),
                    entity.getBusinessFirstSort(),
                    entity.getBusinessSecond(),
                    entity.getBusinessSecondName(),
                    entity.getBusinessSecondDescription(),
                    entity.getBusinessSecondImage(),
                    entity.getBusinessSecondSort(),
                    entity.getBusinessSecondBatchBool(),
                    entity.getBusinessThird(),
                    entity.getBusinessThirdName(),
                    entity.getBusinessThirdDescription(),
                    entity.getBusinessThirdSort(),
                    entity.getUpdateTime(),
                    entity.getBusinessId());
        } catch (Exception e) {
            logger.error("更新业务分类失败", e);
            throw new SQLException("更新业务分类失败：" + e.getMessage());
        }
    }

    /**
     * 删除业务分类（逻辑删除）
     * @param businessId 业务分类 ID
     */
    public void delete(Integer businessId) throws SQLException {
        try {
            String sql = "UPDATE business SET delete_flag = 1 WHERE business_id = ?";
            logger.info("SQL: {}", sql);
            jdbcTemplate.update(sql, businessId);
        } catch (Exception e) {
            logger.error("删除业务分类失败", e);
            throw new SQLException("删除业务分类失败：" + e.getMessage());
        }
    }

    /**
     * 根据 ID 查询业务分类
     * @param businessId 业务分类 ID
     * @return 业务分类实体
     */
    public BusinessEntity findById(Integer businessId) throws SQLException {
        try {
            String sql = "SELECT business_id, business_first, business_first_name, business_first_description, business_first_image, business_first_sort, " +
                    "business_second, business_second_name, business_second_description, business_second_image, business_second_sort, business_second_batch_bool, " +
                    "business_third, business_third_name, business_third_description, business_third_sort, " +
                    "create_time, update_time, delete_flag " +
                    "FROM business WHERE business_id = ? AND delete_flag = 0";
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(BusinessEntity.class), businessId);
        } catch (Exception e) {
            logger.error("根据 ID 查询业务分类失败", e);
            throw new SQLException("根据 ID 查询业务分类失败：" + e.getMessage());
        }
    }
}
