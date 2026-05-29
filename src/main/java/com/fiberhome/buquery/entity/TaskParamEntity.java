package com.fiberhome.buquery.entity;

/**
 * 任务参数实体类
 * 对应数据库task_param表，用于存储任务的查询参数信息
 * 记录每个任务针对每个资源的查询条件（查询类型、查询值、时间范围等）
 */
public class TaskParamEntity {
    /** 参数ID */
    private Integer paramId;
    /** 任务ID */
    private Integer taskId;
    /** 资源编码 */
    private String resourceCode;
    /** 查询ID（唯一标识） */
    private String queryId;
    /** 查询类型（关键词、手机号等） */
    private String queryType;
    /** 查询值 */
    private String queryValue;
    /** 开始时间（时间戳） */
    private Long startTime;
    /** 结束时间（时间戳） */
    private Long endTime;
    /** 创建时间（时间戳） */
    private Long createTime;

    /** 查询类型名称（字典转换，非数据库字段） */
    private String queryTypeName;

    public Integer getParamId() {
        return paramId;
    }

    public void setParamId(Integer paramId) {
        this.paramId = paramId;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public String getResourceCode() {
        return resourceCode;
    }

    public void setResourceCode(String resourceCode) {
        this.resourceCode = resourceCode;
    }

    public String getQueryId() {
        return queryId;
    }

    public void setQueryId(String queryId) {
        this.queryId = queryId;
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

    public Long getStartTime() {
        return startTime;
    }

    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    public Long getEndTime() {
        return endTime;
    }

    public void setEndTime(Long endTime) {
        this.endTime = endTime;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    public String getQueryTypeName() {
        return queryTypeName;
    }

    public void setQueryTypeName(String queryTypeName) {
        this.queryTypeName = queryTypeName;
    }
}
