package com.fiberhome.buquery.entity;

/**
 * 结果实体类
 * 用于存储第三方接口返回的原始结果数据
 * 提供通用字段结构，支持不同接口的数据存储
 */
public class ResultEntity {
    /** 主键ID */
    private Integer id;
    /** 任务ID */
    private Integer taskId;
    /** 接口ID/资源编码 */
    private String interfaceId;
    /** 数据类型 */
    private String dataType;
    /** 创建时间（时间戳） */
    private Long createTime;

    // 解析后的字段，根据不同接口会有不同的字段
    /** 动态字段1，用于存储接口返回的具体数据 */
    private String field1;
    /** 动态字段2，用于存储接口返回的具体数据 */
    private String field2;
    /** 动态字段3，用于存储接口返回的具体数据 */
    private String field3;
    /** 动态字段4，用于存储接口返回的具体数据 */
    private String field4;
    /** 动态字段5，用于存储接口返回的具体数据 */
    private String field5;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public String getInterfaceId() {
        return interfaceId;
    }

    public void setInterfaceId(String interfaceId) {
        this.interfaceId = interfaceId;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }

    public String getField1() {
        return field1;
    }

    public void setField1(String field1) {
        this.field1 = field1;
    }

    public String getField2() {
        return field2;
    }

    public void setField2(String field2) {
        this.field2 = field2;
    }

    public String getField3() {
        return field3;
    }

    public void setField3(String field3) {
        this.field3 = field3;
    }

    public String getField4() {
        return field4;
    }

    public void setField4(String field4) {
        this.field4 = field4;
    }

    public String getField5() {
        return field5;
    }

    public void setField5(String field5) {
        this.field5 = field5;
    }
}
