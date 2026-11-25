package com.campus.repair.controller;

import com.campus.repair.common.BizException;
import com.campus.repair.common.PageResult;
import com.campus.repair.common.R;
import com.campus.repair.common.UserContext;
import com.campus.repair.entity.BizEvaluation;
import com.campus.repair.entity.BizRepairOrder;
import com.campus.repair.mapper.BizEvaluationMapper;
import com.campus.repair.mapper.BizRepairOrderMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 评价 */
@RestController
@RequestMapping("/eval")
public class EvalController {

    @Autowired private BizEvaluationMapper evalMapper;
    @Autowired private BizRepairOrderMapper orderMapper;

    @GetMapping("/page")
    public R<PageResult<BizEvaluation>> page(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize,
                                             @RequestParam(required = false) Long workerId,
                                             @RequestParam(required = false) Integer score) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizEvaluation> list = evalMapper.page(workerId, score);
        PageInfo<BizEvaluation> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }

    @GetMapping("/order/{orderId}")
    public R<?> findByOrder(@PathVariable Long orderId) {
        return R.ok(evalMapper.findByOrder(orderId));
    }

    @Transactional
    @PostMapping
    public R<?> submit(@RequestBody BizEvaluation e) {
        BizRepairOrder o = orderMapper.findById(e.getOrderId());
        if (o == null) throw new BizException("工单不存在");
        if (o.getStatus() != 3) throw new BizException("仅已完成工单可评价");
        e.setUserId(UserContext.userId());
        e.setWorkerId(o.getWorkerId());
        e.setVisible(1);
        evalMapper.insert(e);
        // 工单状态改为已评价
        BizRepairOrder upd = new BizRepairOrder();
        upd.setId(o.getId()); upd.setStatus(4);
        orderMapper.update(upd);
        return R.ok();
    }

    @PutMapping("/visible/{id}/{visible}")
    public R<?> visible(@PathVariable Long id, @PathVariable Integer visible) {
        evalMapper.updateVisible(id, visible); return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> del(@PathVariable Long id) { evalMapper.delete(id); return R.ok(); }
}
