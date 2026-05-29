package com.fiberhome.buquery.entity;

/**
 * 关键词资源关联实体
 * 对应数据库keyword_resource表，用于记录关键词与资源的关联关系
 */
public class KeywordResourceEntity {
    /** 关联ID */
    private Integer id;
    /** 关键词 */
    private String keyword;
    /** 资源编码 */
    private String resourceCode;
    /** 资源名称 */
    private String resourceName;
    /** 创建时间（Unix时间戳） */
    private Long createTime;
    /** 更新时间（Unix时间戳） */
    private Long updateTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getResourceCode() {
        return resourceCode;
    }

    public void setResourceCode(String resourceCode) {
        this.resourceCode = resourceCode;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    public Long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Long updateTime) {
        this.updateTime = updateTime;
    }
}
