package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;

@Data
public class SysLoginLog {
    private Long id;
    private String username;
    private String ip;
    private String ua;
    private Integer status;
    private String msg;
    private Date loginTime;
}
