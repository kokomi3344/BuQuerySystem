package com.fiberhome.buquery.entity;

/**
 * 任务实体类
 * 对应数据库task表，用于存储查询任务的基本信息
 * 记录任务的查询类型、查询值、状态、结果总数等
 */
public class TaskEntity {
    /** 任务ID */
    private Integer taskId;
    /** 应用类型（资源类型标识） */
    private String appType;
    /** 任务名称 */
    private String taskName;
    /** 查询类型（关键词、手机号等） */
    private String queryType;
    /** 查询值 */
    private String queryValue;
    /** 任务状态：pending待执行、running执行中、completed已完成、failed失败 */
    private String status;
    /** 总结果数量（所有资源结果之和） */
    private Integer totalResultCount;
    /** 开始时间（格式化后的字符串） */
    private String startTime;
    /** 结束时间（格式化后的字符串） */
    private String endTime;
    /** 备注 */
    private String remark;
    /** XSP用户信息 */
    private String xspUser;
    /** 创建人 */
    private String createUser;
    /** 创建时间（时间戳） */
    private Long createTime;
    /** 更新人 */
    private String updateUser;
    /** 更新时间（时间戳） */
    private Long updateTime;
    /** 删除标志：0未删除、1已删除 */
    private Integer deleteFlag;

    // 以下字段用于前端展示，非数据库字段
    /** 应用类型名称（字典转换） */
    private String appTypeName;
    /** 状态名称（字典转换） */
    private String statusName;
    /** 查询类型名称（字典转换） */
    private String queryTypeName;

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public String getAppType() {
        return appType;
    }

    public void setAppType(String appType) {
        this.appType = appType;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getQueryType() {
        return queryType;
    }

    public void setQueryType(String queryType) {
        this.queryType = queryType;
    }

    public String getQueryValue() {
        return queryValue;
    }

    public void setQueryValue(String queryValue) {
        this.queryValue = queryValue;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getTotalResultCount() {
        return totalResultCount;
    }

    public void setTotalResultCount(Integer totalResultCount) {
        this.totalResultCount = totalResultCount;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getXspUser() {
        return xspUser;
    }

    public void setXspUser(String xspUser) {
        this.xspUser = xspUser;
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

    public String getAppTypeName() {
        return appTypeName;
    }

    public void setAppTypeName(String appTypeName) {
        this.appTypeName = appTypeName;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public String getQueryTypeName() {
        return queryTypeName;
    }

    public void setQueryTypeName(String queryTypeName) {
        this.queryTypeName = queryTypeName;
    }
}
