package com.campus.repair.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * 分页返回结构
 */
@Data
@AllArgsConstructor
public class PageResult<T> {
    private List<T> rows;
    private long total;

    public static <T> PageResult<T> of(List<T> rows, long total) {
        return new PageResult<>(rows, total);
    }
}
