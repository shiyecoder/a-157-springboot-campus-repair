package com.campus.repair.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class BizWorker {
    private Long id;
    private Long userId;
    private String skills;
    private String area;
    private Integer maxLoad;
    private Integer curLoad;
    private BigDecimal rating;
    private Integer finishCount;
    private Date createTime;
    // 关联字段
    private String realName;
    private String phone;
    private String avatar;
    private String username;
}
