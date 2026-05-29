package com.fiberhome.buquery.entity;

/**
 * 资源业务关联实体
 * 对应数据库resource_business表，用于关联资源与业务分类
 */
public class ResourceBusinessEntity {
    /** 关联ID */
    private Integer id;
    /** 资源编码 */
    private String resourceCode;
    /** 业务分类ID */
    private Integer businessId;
    /** 创建时间（Unix时间戳） */
    private Long createTime;
    /** 更新时间（Unix时间戳） */
    private Long updateTime;
    /** 删除标记：0-未删除，1-已删除 */
    private Integer deleteFlag;

    /** 资源名称（非数据库字段，用于展示） */
    private String resourceName;
    /** 接口备注（非数据库字段，用于展示） */
    private String apiRemark;
    /** 排序序号（非数据库字段，用于展示） */
    private Integer sortOrder;
    
    /** 一级分类编码（非数据库字段，用于展示） */
    private String businessFirst;
    /** 一级分类名称（非数据库字段，用于展示） */
    private String businessFirstName;
    /** 二级分类编码（非数据库字段，用于展示） */
    private String businessSecond;
    /** 二级分类名称（非数据库字段，用于展示） */
    private String businessSecondName;
    /** 三级分类编码（非数据库字段，用于展示） */
    private String businessThird;
    /** 三级分类名称（非数据库字段，用于展示） */
    private String businessThirdName;
    /** 是否需要时间筛选（0否/1是） */
    private Integer timeFilter;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getResourceCode() {
        return resourceCode;
    }

    public void setResourceCode(String resourceCode) {
        this.resourceCode = resourceCode;
    }

    public Integer getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Integer businessId) {
        this.businessId = businessId;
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

    public Integer getDeleteFlag() {
        return deleteFlag;
    }

    public void setDeleteFlag(Integer deleteFlag) {
        this.deleteFlag = deleteFlag;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public String getApiRemark() {
        return apiRemark;
    }

    public void setApiRemark(String apiRemark) {
        this.apiRemark = apiRemark;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getBusinessFirst() {
        return businessFirst;
    }

    public void setBusinessFirst(String businessFirst) {
        this.businessFirst = businessFirst;
    }

    public String getBusinessFirstName() {
        return businessFirstName;
    }

    public void setBusinessFirstName(String businessFirstName) {
        this.businessFirstName = businessFirstName;
    }

    public String getBusinessSecond() {
        return businessSecond;
    }

    public void setBusinessSecond(String businessSecond) {
        this.businessSecond = businessSecond;
    }

    public String getBusinessSecondName() {
        return businessSecondName;
    }

    public void setBusinessSecondName(String businessSecondName) {
        this.businessSecondName = businessSecondName;
    }

    public String getBusinessThird() {
        return businessThird;
    }

    public void setBusinessThird(String businessThird) {
        this.businessThird = businessThird;
    }

    public String getBusinessThirdName() {
        return businessThirdName;
    }

    public void setBusinessThirdName(String businessThirdName) {
        this.businessThirdName = businessThirdName;
    }

    public Integer getTimeFilter() {
        return timeFilter;
    }

    public void setTimeFilter(Integer timeFilter) {
        this.timeFilter = timeFilter;
    }
}
