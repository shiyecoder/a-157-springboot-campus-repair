package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;

@Data
public class BizAiLog {
    private Long id;
    private String apiType;
    private Long userId;
    private String requestMsg;
    private String responseMsg;
    private Integer success;
    private Integer costMs;
    private Date createTime;
    private String userName;
}
