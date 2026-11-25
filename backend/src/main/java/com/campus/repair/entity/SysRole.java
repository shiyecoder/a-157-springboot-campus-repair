package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SysRole {
    private Long id;
    private String roleName;
    private String roleCode;
    private Integer sort;
    private Integer status;
    private String remark;
    private Date createTime;
}
