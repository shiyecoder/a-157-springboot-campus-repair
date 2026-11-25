package com.campus.repair.controller;

import com.campus.repair.common.PageResult;
import com.campus.repair.common.R;
import com.campus.repair.entity.BizBuilding;
import com.campus.repair.entity.BizFaultType;
import com.campus.repair.entity.BizNotice;
import com.campus.repair.mapper.BizBuildingMapper;
import com.campus.repair.mapper.BizFaultTypeMapper;
import com.campus.repair.mapper.BizNoticeMapper;
import com.campus.repair.common.UserContext;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 楼宇 / 故障类型 / 公告
 */
@RestController
@RequestMapping("/biz")
public class BizBaseController {

    @Autowired private BizBuildingMapper buildingMapper;
    @Autowired private BizFaultTypeMapper faultMapper;
    @Autowired private BizNoticeMapper noticeMapper;

    /* ============ 楼宇 ============ */
    @GetMapping("/building/page")
    public R<PageResult<BizBuilding>> buildingPage(@RequestParam(defaultValue = "1") int pageNum,
                                                   @RequestParam(defaultValue = "10") int pageSize,
                                                   @RequestParam(required = false) String name,
                                                   @RequestParam(required = false) String area) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizBuilding> list = buildingMapper.page(name, area);
        PageInfo<BizBuilding> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }
    @GetMapping("/building/list") public R<?> buildingAll() { return R.ok(buildingMapper.listAll()); }
    @PostMapping("/building") public R<?> buildingAdd(@RequestBody BizBuilding b) { buildingMapper.insert(b); return R.ok(); }
    @PutMapping("/building") public R<?> buildingUpdate(@RequestBody BizBuilding b) { buildingMapper.update(b); return R.ok(); }
    @DeleteMapping("/building/{id}") public R<?> buildingDel(@PathVariable Long id) { buildingMapper.delete(id); return R.ok(); }

    /* ============ 故障类型 (树形) ============ */
    @GetMapping("/fault/list") public R<List<BizFaultType>> faultList() {
        List<BizFaultType> all = faultMapper.listAll();
        return R.ok(buildTree(all, 0L));
    }
    @GetMapping("/fault/all") public R<List<BizFaultType>> faultAll() {
        return R.ok(faultMapper.listAll());
    }
    @PostMapping("/fault") public R<?> faultAdd(@RequestBody BizFaultType t) {
        if (t.getParentId() == null) t.setParentId(0L);
        faultMapper.insert(t); return R.ok();
    }
    @PutMapping("/fault") public R<?> faultUpdate(@RequestBody BizFaultType t) { faultMapper.update(t); return R.ok(); }
    @DeleteMapping("/fault/{id}") public R<?> faultDel(@PathVariable Long id) { faultMapper.delete(id); return R.ok(); }

    private List<BizFaultType> buildTree(List<BizFaultType> all, Long pid) {
        List<BizFaultType> result = new java.util.ArrayList<>();
        for (BizFaultType t : all) {
            if (pid.equals(t.getParentId())) {
                t.setChildren(buildTree(all, t.getId()));
                result.add(t);
            }
        }
        return result;
    }

    /* ============ 公告 ============ */
    @GetMapping("/notice/page")
    public R<PageResult<BizNotice>> noticePage(@RequestParam(defaultValue = "1") int pageNum,
                                               @RequestParam(defaultValue = "10") int pageSize,
                                               @RequestParam(required = false) String title) {
        PageHelper.startPage(pageNum, pageSize);
        List<BizNotice> list = noticeMapper.page(title);
        PageInfo<BizNotice> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }
    @GetMapping("/notice/latest") public R<?> noticeLatest() { return R.ok(noticeMapper.latest(5)); }
    @PostMapping("/notice") public R<?> noticeAdd(@RequestBody BizNotice n) {
        n.setPublisher(UserContext.get() == null ? "系统" : UserContext.get().getUsername());
        if (n.getStatus() == null) n.setStatus(1);
        if (n.getType() == null) n.setType(1);
        if (n.getStatus() == 1 && n.getPublishTime() == null) n.setPublishTime(new java.util.Date());
        noticeMapper.insert(n); return R.ok();
    }
    @PutMapping("/notice") public R<?> noticeUpdate(@RequestBody BizNotice n) {
        if (n.getStatus() != null && n.getStatus() == 1 && n.getPublishTime() == null) n.setPublishTime(new java.util.Date());
        noticeMapper.update(n); return R.ok();
    }
    @DeleteMapping("/notice/{id}") public R<?> noticeDel(@PathVariable Long id) { noticeMapper.delete(id); return R.ok(); }
}
