package com.fiberhome.buquery.entity;

import java.util.List;

/**
 * 业务分类实体
 * 对应数据库 business 表，用于管理业务三级分类体系
 */
public class BusinessEntity {
    /** 业务分类ID */
    private Integer businessId;
    /** 一级分类编码 */
    private String businessFirst;
    /** 一级分类名称 */
    private String businessFirstName;
    /** 一级分类描述 */
    private String businessFirstDescription;
    /** 一级分类排序序号 */
    private Integer businessFirstSort;
    /** 一级分类图标 */
    private String businessFirstImage;
    /** 二级分类编码 */
    private String businessSecond;
    /** 二级分类名称 */
    private String businessSecondName;
    /** 二级分类描述 */
    private String businessSecondDescription;
    /** 二级分类排序序号 */
    private Integer businessSecondSort;
    /** 二级分类图标 */
    private String businessSecondImage;
    /** 二级分类是否批量：0-非批量，1-批量 */
    private Integer businessSecondBatchBool;
    /** 三级分类编码 */
    private String businessThird;
    /** 三级分类名称 */
    private String businessThirdName;
    /** 三级分类描述 */
    private String businessThirdDescription;
    /** 三级分类排序序号 */
    private Integer businessThirdSort;
    /** 创建时间（Unix时间戳） */
    private Long createTime;
    /** 更新时间（Unix时间戳） */
    private Long updateTime;
    /** 删除标记：0-未删除，1-已删除 */
    private Integer deleteFlag;
    /** 子分类列表 */
    private List<BusinessEntity> children;

    public Integer getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Integer businessId) {
        this.businessId = businessId;
    }

    public List<BusinessEntity> getChildren() {
        return children;
    }

    public void setChildren(List<BusinessEntity> children) {
        this.children = children;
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

    public String getBusinessFirstDescription() {
        return businessFirstDescription;
    }

    public void setBusinessFirstDescription(String businessFirstDescription) {
        this.businessFirstDescription = businessFirstDescription;
    }

    public Integer getBusinessFirstSort() {
        return businessFirstSort;
    }

    public void setBusinessFirstSort(Integer businessFirstSort) {
        this.businessFirstSort = businessFirstSort;
    }

    public String getBusinessFirstImage() {
        return businessFirstImage;
    }

    public void setBusinessFirstImage(String businessFirstImage) {
        this.businessFirstImage = businessFirstImage;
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

    public String getBusinessSecondDescription() {
        return businessSecondDescription;
    }

    public void setBusinessSecondDescription(String businessSecondDescription) {
        this.businessSecondDescription = businessSecondDescription;
    }

    public Integer getBusinessSecondSort() {
        return businessSecondSort;
    }

    public void setBusinessSecondSort(Integer businessSecondSort) {
        this.businessSecondSort = businessSecondSort;
    }

    public String getBusinessSecondImage() {
        return businessSecondImage;
    }

    public void setBusinessSecondImage(String businessSecondImage) {
        this.businessSecondImage = businessSecondImage;
    }

    public Integer getBusinessSecondBatchBool() {
        return businessSecondBatchBool;
    }

    public void setBusinessSecondBatchBool(Integer businessSecondBatchBool) {
        this.businessSecondBatchBool = businessSecondBatchBool;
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

    public String getBusinessThirdDescription() {
        return businessThirdDescription;
    }

    public void setBusinessThirdDescription(String businessThirdDescription) {
        this.businessThirdDescription = businessThirdDescription;
    }

    public Integer getBusinessThirdSort() {
        return businessThirdSort;
    }

    public void setBusinessThirdSort(Integer businessThirdSort) {
        this.businessThirdSort = businessThirdSort;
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
}
