package com.campus.repair.controller;

import com.campus.repair.common.PageResult;
import com.campus.repair.common.R;
import com.campus.repair.entity.BizAiLog;
import com.campus.repair.mapper.BizAiLogMapper;
import com.campus.repair.mapper.BizRepairOrderMapper;
import com.campus.repair.mapper.BizWorkerMapper;
import com.campus.repair.mapper.SysUserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 数据看板 + AI 日志 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired private BizRepairOrderMapper orderMapper;
    @Autowired private BizAiLogMapper aiLogMapper;
    @Autowired private BizWorkerMapper workerMapper;
    @Autowired private SysUserMapper userMapper;

    @GetMapping("/overview")
    public R<?> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalOrders", orderMapper.countAll());
        data.put("pending", orderMapper.countByStatus(0));
        data.put("processing", orderMapper.countByStatus(2));
        data.put("done", orderMapper.countByStatus(3) + orderMapper.countByStatus(4));
        data.put("today", orderMapper.countToday());
        data.put("totalUsers", userMapper.count());
        data.put("aiTotal", aiLogMapper.count());
        long aiTotal = aiLogMapper.count();
        long aiSucc = aiLogMapper.countSuccess();
        data.put("aiAccuracy", aiTotal == 0 ? 100 : Math.round(aiSucc * 1000.0 / aiTotal) / 10.0);
        return R.ok(data);
    }

    @GetMapping("/trend")
    public R<List<Map<String, Object>>> trend() { return R.ok(orderMapper.trend30()); }

    @GetMapping("/fault-type")
    public R<List<Map<String, Object>>> faultType() { return R.ok(orderMapper.faultTypeStat()); }

    @GetMapping("/building")
    public R<List<Map<String, Object>>> building() { return R.ok(orderMapper.buildingStat()); }

    @GetMapping("/worker-top")
    public R<List<Map<String, Object>>> workerTop() { return R.ok(workerMapper.workloadTop(10)); }

    @GetMapping("/status")
    public R<List<Map<String, Object>>> statusStat() { return R.ok(orderMapper.statusStat()); }

    @GetMapping("/ai-stat")
    public R<List<Map<String, Object>>> aiStat() { return R.ok(orderMapper.aiAccuracyStat()); }

    /* AI 日志 */
    @GetMapping("/ai-log")
    public R<PageResult<BizAiLog>> aiLog(@RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int pageSize,
                                         @RequestParam(required = false) String apiType) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizAiLog> list = aiLogMapper.page(apiType);
        PageInfo<BizAiLog> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }
}
