package com.fiberhome.buquery.app;

import com.fiberhome.buquery.dao.ResourceDao;
import com.fiberhome.buquery.dao.ResourceFieldMetadataDao;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.entity.ResourceFieldMetadataEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 元数据更新器
 * 负责管理资源字段元数据表的更新和维护
 * 核心功能：
 * 1. 更新字段元数据（upsert操作：存在则更新，不存在则插入）
 * 2. 定时同步资源元数据（每月1号凌晨0点执行）
 * 元数据表用于控制结果页表格的展示字段、字段名称、排序等
 */
@Component
public class MetadataUpdater {

    private static final Logger logger = LoggerFactory.getLogger(MetadataUpdater.class);

    @Autowired
    private ResourceFieldMetadataDao metadataDao;

    @Autowired
    private ResourceDao resourceDao;

    @Autowired
    private ApiClient apiClient;

    /**
     * 更新字段元数据
     * 遍历字段列表，为每个字段设置默认值后执行upsert操作
     * upsert逻辑：根据resourceCode和fieldNameEn判断记录是否存在
     * - 存在：更新字段信息
     * - 不存在：插入新记录
     * @param resourceCode 资源编码
     * @param fields 字段元数据列表
     */
    public void updateMetadata(String resourceCode, List<ResourceFieldMetadataEntity> fields) {
        if (fields == null || fields.isEmpty()) {
            logger.info("没有字段元数据需要更新: resourceCode={}", resourceCode);
            return;
        }

        try {
            for (ResourceFieldMetadataEntity field : fields) {
                field.setResourceCode(resourceCode);
                if (field.getIsDisplay() == null) {
                    field.setIsDisplay(1);
                }
                if (field.getDisplayOrder() == null) {
                    field.setDisplayOrder(0);
                }
                if (field.getCreateTime() == null) {
                    field.setCreateTime(System.currentTimeMillis() / 1000);
                }
                if (field.getCreateUser() == null) {
                    field.setCreateUser("system");
                }

                metadataDao.upsert(field);
                logger.info("元数据已更新: resourceCode={}, fieldNameEn={}", resourceCode, field.getFieldNameEn());
            }
            
            logger.info("元数据批量更新完成: resourceCode={}, 共{}个字段", resourceCode, fields.size());
        } catch (Exception e) {
            logger.error("更新元数据失败: resourceCode={}", resourceCode, e);
        }
    }

    /**
     * 定时任务：每月1号凌晨0点爬取所有资源接口，更新元数据
     * 使用cron表达式：0 0 0 1 * ?
     * 处理流程：
     * 1. 获取所有启用的资源
     * 2. 遍历每个资源，调用接口获取最新字段元数据
     * 3. 更新元数据表
     * 注意：当前为预留接口，具体实现需要根据第三方接口是否提供元数据接口来决定
     */
    @Scheduled(cron = "0 0 0 1 * ?")
    public void scheduledUpdate() {
        logger.info("开始执行元数据定时同步任务...");

        try {
            // 1. 获取所有启用的资源
            List<ResourceEntity> resources = resourceDao.getAll();
            logger.info("获取到 {} 个启用的资源", resources.size());

            // 2. 遍历每个资源，调用接口获取最新字段元数据
            for (ResourceEntity resource : resources) {
                try {
                    logger.info("开始同步资源元数据: resourceCode={}", resource.getResourceCode());
                    
                    // TODO: 调用接口获取元数据（具体实现取决于第三方接口是否提供元数据接口）
                    // 这里预留接口调用逻辑
                    // String metadataResponse = apiClient.requestMetadata(resource.getResourceCode());
                    // List<ResourceFieldMetadataEntity> fields = parseMetadata(metadataResponse);
                    // updateMetadata(resource.getResourceCode(), fields);
                    
                    logger.info("资源元数据同步完成: resourceCode={}", resource.getResourceCode());
                } catch (Exception e) {
                    logger.error("同步资源元数据失败: resourceCode={}", resource.getResourceCode(), e);
                }
            }

            logger.info("元数据定时同步任务执行完成");
        } catch (Exception e) {
            logger.error("元数据定时同步任务执行异常", e);
        }
    }
}
