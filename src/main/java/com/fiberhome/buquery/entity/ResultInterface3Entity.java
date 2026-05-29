package com.fiberhome.buquery.entity;

import java.beans.ConstructorProperties;

/**
 * 接口3结果实体类
 * 对应数据库result_interface_3表，用于存储特定第三方接口返回的结果数据
 * 该表结构根据接口返回字段动态定义，提供5个通用字段存储数据
 */
public class ResultInterface3Entity {
    /** 主键ID */
    private Integer id;
    /** 任务ID */
    private Integer taskId;
    /** 操作ID/指令ID */
    private String opId;
    /** 接口ID/资源编码 */
    private String interfaceId;
    /** 数据类型 */
    private String dataType;
    /** 动态字段1，存储接口返回的具体业务数据 */
    private String field1;
    /** 动态字段2，存储接口返回的具体业务数据 */
    private String field2;
    /** 动态字段3，存储接口返回的具体业务数据 */
    private String field3;
    /** 动态字段4，存储接口返回的具体业务数据 */
    private String field4;
    /** 动态字段5，存储接口返回的具体业务数据 */
    private String field5;
    /** 创建时间（时间戳） */
    private Long createTime;

    @ConstructorProperties({"id", "task_id", "op_id", "interface_id", "data_type", "field1", "field2", "field3", "field4", "field5", "create_time"})
    public ResultInterface3Entity(Integer id, Integer taskId, String opId, String interfaceId, String dataType, String field1, String field2, String field3, String field4, String field5, Long createTime) {
        this.id = id;
        this.taskId = taskId;
        this.opId = opId;
        this.interfaceId = interfaceId;
        this.dataType = dataType;
        this.field1 = field1;
        this.field2 = field2;
        this.field3 = field3;
        this.field4 = field4;
        this.field5 = field5;
        this.createTime = createTime;
    }

    public ResultInterface3Entity() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getTaskId() { return taskId; }
    public void setTaskId(Integer taskId) { this.taskId = taskId; }
    public String getOpId() { return opId; }
    public void setOpId(String opId) { this.opId = opId; }
    public String getInterfaceId() { return interfaceId; }
    public void setInterfaceId(String interfaceId) { this.interfaceId = interfaceId; }
    public String getDataType() { return dataType; }
    public void setDataType(String dataType) { this.dataType = dataType; }
    public String getField1() { return field1; }
    public void setField1(String field1) { this.field1 = field1; }
    public String getField2() { return field2; }
    public void setField2(String field2) { this.field2 = field2; }
    public String getField3() { return field3; }
    public void setField3(String field3) { this.field3 = field3; }
    public String getField4() { return field4; }
    public void setField4(String field4) { this.field4 = field4; }
    public String getField5() { return field5; }
    public void setField5(String field5) { this.field5 = field5; }
    public Long getCreateTime() { return createTime; }
    public void setCreateTime(Long createTime) { this.createTime = createTime; }
}
