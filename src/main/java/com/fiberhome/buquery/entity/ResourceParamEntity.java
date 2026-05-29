package com.fiberhome.buquery.entity;

/**
 * 资源参数实体
 * 对应数据库resource_param表，用于配置资源支持的查询类型与第三方接口参数的映射关系
 */
public class ResourceParamEntity {
    /** 参数ID */

    private Integer id;
    /** 资源编码 */
    private String resourceCode;
    /** 查询类型编码（前端展示用） */
    private String queryType;
    /** 第三方接口参数名（实际请求用） */
    private String apiQueryType;
    /** 创建时间（Unix时间戳） */
    private Long createTime;
    /** 更新时间（Unix时间戳） */
    private Long updateTime;
    /** 删除标记：0-未删除，1-已删除 */
    private Integer deleteFlag;
    /** API 查询名字（中文名称） */
    private String apiQueryTypeCn;
    /** 是否时间筛选字段：0-否，1-是 */
    private Integer isTimeField;

    /** 查询类型名称（非数据库字段，用于展示） */
    private String queryTypeName;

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

    public String getQueryType() {
        return queryType;
    }

    public void setQueryType(String queryType) {
        this.queryType = queryType;
    }

    public String getApiQueryType() {
        return apiQueryType;
    }

    public void setApiQueryType(String apiQueryType) {
        this.apiQueryType = apiQueryType;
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

    public String getApiQueryTypeCn() {
        return apiQueryTypeCn;
    }

    public void setApiQueryTypeCn(String apiQueryTypeCn) {
        this.apiQueryTypeCn = apiQueryTypeCn;
    }

    public Integer getIsTimeField() {
        return isTimeField;
    }

    public void setIsTimeField(Integer isTimeField) {
        this.isTimeField = isTimeField;
    }

    public String getQueryTypeName() {
        return queryTypeName;
    }

    public void setQueryTypeName(String queryTypeName) {
        this.queryTypeName = queryTypeName;
    }
}
