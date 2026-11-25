package com.campus.repair.controller;

import com.campus.repair.common.BizException;
import com.campus.repair.common.PageResult;
import com.campus.repair.common.R;
import com.campus.repair.common.UserContext;
import com.campus.repair.entity.*;
import com.campus.repair.mapper.*;
import com.campus.repair.service.BaiduAiService;
import com.campus.repair.service.RepairOrderService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 报修工单 */
@RestController
@RequestMapping("/repair")
public class RepairController {

    @Autowired private RepairOrderService orderService;
    @Autowired private BizRepairOrderMapper orderMapper;
    @Autowired private BizRepairImageMapper imageMapper;
    @Autowired private BizRepairRecordMapper recordMapper;
    @Autowired private BizWorkerMapper workerMapper;
    @Autowired private BaiduAiService aiService;

    /** 列表分页：管理员看全部；学生看自己；维修员看自己 */
    @GetMapping("/page")
    public R<PageResult<BizRepairOrder>> page(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) Integer status,
                                              @RequestParam(required = false) Long faultTypeId,
                                              @RequestParam(required = false) String kw,
                                              @RequestParam(required = false) String startDate,
                                              @RequestParam(required = false) String endDate,
                                              @RequestParam(required = false) String scope) {
        UserContext.LoginUser u = UserContext.get();
        Long userId = null, workerId = null;
        if ("my".equals(scope) && u != null) {
            userId = u.getId();
        } else if ("worker".equals(scope) && u != null) {
            BizWorker w = workerMapper.findByUserId(u.getId());
            if (w != null) workerId = w.getId();
            else workerId = -1L;
        }
        PageHelper.startPage(pageNum, pageSize);
        List<BizRepairOrder> list = orderMapper.page(status, faultTypeId, userId, workerId, kw, startDate, endDate);
        PageInfo<BizRepairOrder> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }

    /** 详情含图片 & 维修过程 */
    @GetMapping("/{id}")
    public R<?> detail(@PathVariable Long id) {
        BizRepairOrder o = orderMapper.findById(id);
        if (o == null) throw new BizException("工单不存在");
        Map<String, Object> data = new HashMap<>();
        data.put("order", o);
        data.put("images", imageMapper.findByOrder(id));
        data.put("records", recordMapper.findByOrder(id));
        return R.ok(data);
    }

    /** 提交报修 */
    @PostMapping
    public R<?> submit(@RequestBody Map<String, Object> body) {
        BizRepairOrder o = new BizRepairOrder();
        o.setTitle((String) body.get("title"));
        if (body.get("buildingId") != null) o.setBuildingId(Long.valueOf(body.get("buildingId").toString()));
        o.setRoom((String) body.get("room"));
        if (body.get("faultTypeId") != null) o.setFaultTypeId(Long.valueOf(body.get("faultTypeId").toString()));
        o.setDescription((String) body.get("description"));
        if (body.get("urgency") != null) o.setUrgency(Integer.valueOf(body.get("urgency").toString()));
        o.setUserId(UserContext.userId());
        o.setAiRecognized((String) body.get("aiRecognized"));
        @SuppressWarnings("unchecked")
        List<String> images = (List<String>) body.get("images");
        Long id = orderService.submit(o, images);
        return R.ok(id);
    }

    /** 取消（学生） */
    @PutMapping("/cancel/{id}")
    public R<?> cancel(@PathVariable Long id) {
        orderService.cancel(id, UserContext.userId()); return R.ok();
    }

    /** 智能派单（管理员） */
    @PutMapping("/auto-assign/{id}")
    public R<?> autoAssign(@PathVariable Long id) { return R.ok(orderService.autoAssign(id)); }

    /** 手动派单 */
    @PutMapping("/assign/{id}/{workerId}")
    public R<?> assign(@PathVariable Long id, @PathVariable Long workerId) {
        return R.ok(orderService.assign(id, workerId));
    }

    /** 接单 */
    @PutMapping("/accept/{id}")
    public R<?> accept(@PathVariable Long id) {
        BizWorker w = workerMapper.findByUserId(UserContext.userId());
        if (w == null) throw new BizException("非维修员");
        orderService.accept(id, w.getId()); return R.ok();
    }

    /** 拒单 */
    @PutMapping("/reject/{id}")
    public R<?> reject(@PathVariable Long id) {
        BizWorker w = workerMapper.findByUserId(UserContext.userId());
        if (w == null) throw new BizException("非维修员");
        orderService.reject(id, w.getId()); return R.ok();
    }

    /** 完成 */
    @PostMapping("/finish/{id}")
    public R<?> finish(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        BizRepairRecord rec = new BizRepairRecord();
        rec.setProcess((String) body.get("process"));
        rec.setMaterial((String) body.get("material"));
        if (body.get("costMinutes") != null) rec.setCostMinutes(Integer.valueOf(body.get("costMinutes").toString()));
        @SuppressWarnings("unchecked") List<String> before = (List<String>) body.get("beforeImages");
        @SuppressWarnings("unchecked") List<String> after  = (List<String>) body.get("afterImages");
        orderService.finish(id, rec, before, after);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { orderMapper.delete(id); return R.ok(); }

    /** AI 图像识别 */
    @PostMapping("/ai/image")
    public R<?> aiImage(@RequestBody Map<String, String> body) {
        String r = aiService.recognizeImage(UserContext.userId(), body.get("url"));
        Map<String,String> res = new HashMap<>(); res.put("result", r);
        return R.ok(res);
    }

    /** AI 文本分类 */
    @PostMapping("/ai/text")
    public R<?> aiText(@RequestBody Map<String, String> body) {
        String r = aiService.classifyText(UserContext.userId(), body.get("text"));
        Map<String,String> res = new HashMap<>(); res.put("result", r);
        return R.ok(res);
    }
}
