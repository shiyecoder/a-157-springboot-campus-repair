package com.campus.repair.controller;

import com.campus.repair.common.PageResult;
import com.campus.repair.common.R;
import com.campus.repair.entity.BizWorker;
import com.campus.repair.mapper.BizWorkerMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** 维修员管理 */
@RestController
@RequestMapping("/biz/worker")
public class BizWorkerController {

    @Autowired private BizWorkerMapper workerMapper;

    @GetMapping("/page")
    public R<PageResult<BizWorker>> page(@RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int pageSize,
                                         @RequestParam(required = false) String name,
                                         @RequestParam(required = false) String area) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizWorker> list = workerMapper.page(name, area);
        PageInfo<BizWorker> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }

    @GetMapping("/list") public R<?> all() { return R.ok(workerMapper.listAll()); }

    @PostMapping public R<?> add(@RequestBody BizWorker w) {
        if (w.getMaxLoad() == null) w.setMaxLoad(5);
        if (w.getCurLoad() == null) w.setCurLoad(0);
        if (w.getRating() == null) w.setRating(new java.math.BigDecimal("5.00"));
        if (w.getFinishCount() == null) w.setFinishCount(0);
        workerMapper.insert(w); return R.ok();
    }
    @PutMapping public R<?> update(@RequestBody BizWorker w) { workerMapper.update(w); return R.ok(); }
    @DeleteMapping("/{id}") public R<?> del(@PathVariable Long id) { workerMapper.delete(id); return R.ok(); }
}
