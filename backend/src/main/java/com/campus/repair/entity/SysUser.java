package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private Integer gender;
    private String className;
    private String dorm;
    private Integer status;
    private String remark;
    private Date createTime;
    private Date updateTime;
    // 扩展字段
    private String roleCode;
    private String roleName;
}
