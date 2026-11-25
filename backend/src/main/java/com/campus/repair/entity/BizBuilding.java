package com.campus.repair.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class BizBuilding {
    private Long id;
    private String code;
    private String name;
    private String area;
    private Integer floors;
    private String contact;
    private String phone;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private String remark;
    private Date createTime;
}
