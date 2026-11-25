package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;

@Data
public class BizRepairImage {
    private Long id;
    private Long orderId;
    private String url;
    private Integer type;
    private Date createTime;
}
