package com.fiberhome.buquery.entity;

/**
 * 资源视图对象
 * 用于封装任务列表中每个资源的状态和结果信息
 * 在任务列表页面展示每个资源的执行结果
 */
public class ResourceVO {
    /** 资源编码 */
    private String resourceCode;
    /** 资源名称 */
    private String resourceName;
    /** 接口备注 */
    private String apiRemark;
    /** 排序顺序 */
    private Integer sortOrder;
    /** 状态：success 成功、failed 失败 */
    private String status;
    /** 结果数量 */
    private Integer resultCount;
    /** 开始时间（时间戳） */
    private Long startTime;
    /** 完成时间（时间戳） */
    private Long completeTime;
    /** 失败原因 */
    private String errorMsg;
    /** 该resourceCode下的总指令数 */
    private Integer totalCount;
    /** 成功数 */
    private Integer successCount;
    /** 失败数 */
    private Integer failCount;
    /** 合并后的失败原因 */
    private String mergedErrorMsg;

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getResultCount() {
        return resultCount;
    }

    public void setResultCount(Integer resultCount) {
        this.resultCount = resultCount;
    }

    public Long getCompleteTime() {
        return completeTime;
    }

    public void setCompleteTime(Long completeTime) {
        this.completeTime = completeTime;
    }

    public Long getStartTime() {
        return startTime;
    }

    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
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

    public String getMergedErrorMsg() {
        return mergedErrorMsg;
    }

    public void setMergedErrorMsg(String mergedErrorMsg) {
        this.mergedErrorMsg = mergedErrorMsg;
    }
}
