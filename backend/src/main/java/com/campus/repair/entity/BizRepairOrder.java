package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class BizRepairOrder {
    private Long id;
    private String orderNo;
    private String title;
    private Long buildingId;
    private String room;
    private Long faultTypeId;
    private String description;
    private Integer urgency;
    private Integer status;
    private Long userId;
    private Long workerId;
    private String aiRecognized;
    private Date assignTime;
    private Date finishTime;
    private Date createTime;
    private Date updateTime;
    // 关联字段
    private String buildingName;
    private String faultTypeName;
    private String userName;
    private String workerName;
    private List<String> images;
}
