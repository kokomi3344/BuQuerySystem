package com.fiberhome.buquery.entity;

import java.util.List;

public class TaskListVO {
    private Integer taskId;
    private String appType;
    private String appTypeName;
    private String taskName;
    private String queryType;
    private String queryTypeName;
    private String queryValue;
    private String status;
    private String statusName;
    private Integer totalResultCount;
    private Long startTime;
    private Long endTime;
    private Long paramStartTime;
    private Long paramEndTime;
    private String paramStartTimeStr;
    private String paramEndTimeStr;
    private String startTimeStr;
    private String endTimeStr;
    private String createUser;
    private Long createTime;
    private String remark;

    private List<ResourceVO> resources;
    /** 该任务下所有 resourceCode 的总指令数 */
    private Integer totalCount;
    /** 该任务下所有 resourceCode 的成功指令数 */
    private Integer successCount;
    /** 该任务下所有 resourceCode 的失败指令数 */
    private Integer failCount;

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

    public String getAppTypeName() {
        return appTypeName;
    }

    public void setAppTypeName(String appTypeName) {
        this.appTypeName = appTypeName;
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

    public String getQueryTypeName() {
        return queryTypeName;
    }

    public void setQueryTypeName(String queryTypeName) {
        this.queryTypeName = queryTypeName;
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

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public Integer getTotalResultCount() {
        return totalResultCount;
    }

    public void setTotalResultCount(Integer totalResultCount) {
        this.totalResultCount = totalResultCount;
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

    public String getStartTimeStr() {
        return startTimeStr;
    }

    public void setStartTimeStr(String startTimeStr) {
        this.startTimeStr = startTimeStr;
    }

    public String getEndTimeStr() {
        return endTimeStr;
    }

    public void setEndTimeStr(String endTimeStr) {
        this.endTimeStr = endTimeStr;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Long getParamStartTime() {
        return paramStartTime;
    }

    public void setParamStartTime(Long paramStartTime) {
        this.paramStartTime = paramStartTime;
    }

    public Long getParamEndTime() {
        return paramEndTime;
    }

    public void setParamEndTime(Long paramEndTime) {
        this.paramEndTime = paramEndTime;
    }

    public String getParamStartTimeStr() {
        return paramStartTimeStr;
    }

    public void setParamStartTimeStr(String paramStartTimeStr) {
        this.paramStartTimeStr = paramStartTimeStr;
    }

    public String getParamEndTimeStr() {
        return paramEndTimeStr;
    }

    public void setParamEndTimeStr(String paramEndTimeStr) {
        this.paramEndTimeStr = paramEndTimeStr;
    }

    public List<ResourceVO> getResources() {
        return resources;
    }

    public void setResources(List<ResourceVO> resources) {
        this.resources = resources;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
    }

    public Integer getFailCount() {
        return failCount;
    }

    public void setFailCount(Integer failCount) {
        this.failCount = failCount;
    }
}
