package com.fiberhome.buquery.entity;

/**
 * 资源实体
 * 对应数据库resource表，用于管理第三方数据源配置信息
 */
public class ResourceEntity {
    /** 资源ID */
    private Integer id;
    /** 资源编码，唯一标识，同时作为结果表名 */
    private String resourceCode;
    /** 资源名称 */
    private String resourceName;
    /** 第三方接口URL */
    private String apiUrl;
    /** 请求方式：GET/POST */
    private String apiMethod;
    /** 结果存储表名 */
    private String resultTable;
    /** 接口备注说明 */
    private String apiRemark;
    /** 是否需要Schema信息 */
    private Integer needSchema;
    /** 是否需要 Token 认证：0-不需要，1-需要 */
    private Integer needToken;
    /** Token 获取接口 URL */
    private String tokenUrl;
    /** 是否需要时间筛选：0-不需要，1-需要 */
    private Integer needTimeFilter;
    /** 资源状态：0-停用，1-启用 */
    private Integer status;
    /** 排序序号 */
    private Integer sortOrder;
    /** 创建人 */
    private String createUser;
    /** 创建时间（Unix时间戳） */
    private Long createTime;
    /** 更新人 */
    private String updateUser;
    /** 更新时间（Unix时间戳） */
    private Long updateTime;
    /** 删除标记：0-未删除，1-已删除 */
    private Integer deleteFlag;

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

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getApiMethod() {
        return apiMethod;
    }

    public void setApiMethod(String apiMethod) {
        this.apiMethod = apiMethod;
    }

    public String getResultTable() {
        return resultTable;
    }

    public void setResultTable(String resultTable) {
        this.resultTable = resultTable;
    }

    public String getApiRemark() {
        return apiRemark;
    }

    public void setApiRemark(String apiRemark) {
        this.apiRemark = apiRemark;
    }

    public Integer getNeedSchema() {
        return needSchema;
    }

    public void setNeedSchema(Integer needSchema) {
        this.needSchema = needSchema;
    }

    public Integer getNeedToken() {
        return needToken;
    }

    public void setNeedToken(Integer needToken) {
        this.needToken = needToken;
    }

    public String getTokenUrl() {
        return tokenUrl;
    }

    public void setTokenUrl(String tokenUrl) {
        this.tokenUrl = tokenUrl;
    }

    public Integer getNeedTimeFilter() {
        return needTimeFilter;
    }

    public void setNeedTimeFilter(Integer needTimeFilter) {
        this.needTimeFilter = needTimeFilter;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getCreateUser() {
        return createUser;
    }

    public void setCreateUser(String createUser) {
        this.createUser = createUser;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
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
}
