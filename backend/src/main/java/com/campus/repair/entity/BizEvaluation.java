package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;

@Data
public class BizEvaluation {
    private Long id;
    private Long orderId;
    private Long userId;
    private Long workerId;
    private Integer score;
    private String tags;
    private String content;
    private Integer visible;
    private Date createTime;
    private String userName;
    private String workerName;
    private String orderTitle;
    private String orderNo;
}
