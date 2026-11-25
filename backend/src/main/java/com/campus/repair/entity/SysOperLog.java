package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SysOperLog {
    private Long id;
    private String username;
    private String module;
    private String action;
    private String url;
    private String method;
    private String params;
    private Integer costMs;
    private Date operTime;
}
