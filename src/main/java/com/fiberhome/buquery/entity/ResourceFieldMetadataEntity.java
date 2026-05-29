package com.fiberhome.buquery.entity;

/**
 * 资源字段元数据实体
 * 对应数据库resource_field_metadata表，用于管理第三方接口返回字段的元数据信息
 * 控制结果页表格的展示字段、字段名称、排序等
 */
public class ResourceFieldMetadataEntity {
    /** 元数据ID */
    private Integer id;
    /** 资源编码 */
    private String resourceCode;
    /** 字段英文名（第三方接口返回的字段名） */
    private String fieldNameEn;
    /** 字段中文名（展示用） */
    private String fieldNameCn;
    /** 显示字段名（表头展示名称） */
    private String showFieldName;
    /** 展示字段名（英文） */
    private String showFieldEn;
    /** 字段类型：varchar、int、bigint、text 等 */
    private String fieldType;
    /** 字段格式化规则 */
    private String fieldFormat;
    /** 字段格式化函数名（如formatTimestamp、ipToLong等） */
    private String fieldFormatFunction;
    /** 是否展示：0-不展示，1-展示 */
    private Integer isDisplay;
    /** 展示排序序号 */
    private Integer displayOrder;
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

    public String getFieldNameEn() {
        return fieldNameEn;
    }

    public void setFieldNameEn(String fieldNameEn) {
        this.fieldNameEn = fieldNameEn;
    }

    public String getFieldNameCn() {
        return fieldNameCn;
    }

    public void setFieldNameCn(String fieldNameCn) {
        this.fieldNameCn = fieldNameCn;
    }

    public String getShowFieldName() {
        return showFieldName;
    }

    public void setShowFieldName(String showFieldName) {
        this.showFieldName = showFieldName;
    }

    public String getShowFieldEn() {
        return showFieldEn;
    }

    public void setShowFieldEn(String showFieldEn) {
        this.showFieldEn = showFieldEn;
    }

    public String getFieldType() {
        return fieldType;
    }

    public void setFieldType(String fieldType) {
        this.fieldType = fieldType;
    }

    public String getFieldFormat() {
        return fieldFormat;
    }

    public void setFieldFormat(String fieldFormat) {
        this.fieldFormat = fieldFormat;
    }

    public String getFieldFormatFunction() {
        return fieldFormatFunction;
    }

    public void setFieldFormatFunction(String fieldFormatFunction) {
        this.fieldFormatFunction = fieldFormatFunction;
    }

    public Integer getIsDisplay() {
        return isDisplay;
    }

    public void setIsDisplay(Integer isDisplay) {
        this.isDisplay = isDisplay;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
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
