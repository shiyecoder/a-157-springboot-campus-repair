package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;

@Data
public class BizRepairRecord {
    private Long id;
    private Long orderId;
    private Long workerId;
    private String process;
    private String material;
    private Integer costMinutes;
    private Date createTime;
    private String workerName;
}
