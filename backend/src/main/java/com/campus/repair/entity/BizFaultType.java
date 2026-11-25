package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class BizFaultType {
    private Long id;
    private Long parentId;
    private String name;
    private String code;
    private String description;
    private Integer sort;
    private Date createTime;
    private List<BizFaultType> children;
    private String parentName;
}
