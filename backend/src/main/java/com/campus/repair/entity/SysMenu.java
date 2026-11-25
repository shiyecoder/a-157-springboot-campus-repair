package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class SysMenu {
    private Long id;
    private Long parentId;
    private String menuName;
    private String menuType;
    private String path;
    private String component;
    private String perms;
    private String icon;
    private Integer sort;
    private Integer visible;
    private Integer status;
    private Date createTime;
    private List<SysMenu> children;
}
