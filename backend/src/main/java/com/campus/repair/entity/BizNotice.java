package com.campus.repair.entity;

import lombok.Data;
import java.util.Date;

@Data
public class BizNotice {
    private Long id;
    private String title;
    private String content;
    private String publisher;
    private Integer type;
    private Integer status;
    private Date publishTime;
    private Date createTime;
}
