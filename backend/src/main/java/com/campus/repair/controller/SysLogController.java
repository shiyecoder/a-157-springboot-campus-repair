package com.campus.repair.controller;

import com.campus.repair.common.PageResult;
import com.campus.repair.common.R;
import com.campus.repair.entity.SysLoginLog;
import com.campus.repair.entity.SysOperLog;
import com.campus.repair.mapper.SysLogMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统日志
 */
@RestController
@RequestMapping("/sys/log")
public class SysLogController {

    @Autowired private SysLogMapper logMapper;

    @GetMapping("/login")
    public R<PageResult<SysLoginLog>> loginPage(@RequestParam(defaultValue = "1") int pageNum,
                                                @RequestParam(defaultValue = "10") int pageSize,
                                                @RequestParam(required = false) String username) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysLoginLog> list = logMapper.pageLogin(username);
        PageInfo<SysLoginLog> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }

    @GetMapping("/oper")
    public R<PageResult<SysOperLog>> operPage(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) String username,
                                              @RequestParam(required = false) String module) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysOperLog> list = logMapper.pageOper(username, module);
        PageInfo<SysOperLog> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }
}
