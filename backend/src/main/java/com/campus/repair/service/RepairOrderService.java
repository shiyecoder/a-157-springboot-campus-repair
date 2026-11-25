package com.campus.repair.service;

import com.campus.repair.common.BizException;
import com.campus.repair.entity.BizRepairImage;
import com.campus.repair.entity.BizRepairOrder;
import com.campus.repair.entity.BizRepairRecord;
import com.campus.repair.entity.BizWorker;
import com.campus.repair.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 工单服务
 */
@Slf4j
@Service
public class RepairOrderService {

    @Autowired private BizRepairOrderMapper orderMapper;
    @Autowired private BizRepairImageMapper imageMapper;
    @Autowired private BizRepairRecordMapper recordMapper;
    @Autowired private BizWorkerMapper workerMapper;

    /**
     * 提交报修
     */
    @Transactional
    public Long submit(BizRepairOrder o, List<String> images) {
        o.setOrderNo(buildOrderNo());
        o.setStatus(0);
        if (o.getUrgency() == null) o.setUrgency(1);
        orderMapper.insert(o);
        if (images != null) {
            for (String url : images) {
                BizRepairImage img = new BizRepairImage();
                img.setOrderId(o.getId()); img.setUrl(url); img.setType(0);
                imageMapper.insert(img);
            }
        }
        return o.getId();
    }

    /**
     * 智能派单：选择得分最高的维修员
     * Score = 0.4*距离 + 0.3*技能匹配 + 0.3*(1-当前任务/最大负载)
     * 这里简化为仅考虑负载与技能 (区域为加分项)
     */
    public Long autoAssign(Long orderId) {
        BizRepairOrder o = orderMapper.findById(orderId);
        if (o == null) throw new BizException("工单不存在");
        List<BizWorker> workers = workerMapper.listAll();
        BizWorker best = null;
        double bestScore = -1;
        for (BizWorker w : workers) {
            if (w.getCurLoad() >= w.getMaxLoad()) continue;
            double load = 1.0 - (w.getCurLoad() * 1.0 / w.getMaxLoad());
            double rating = w.getRating().doubleValue() / 5.0;
            double score = 0.6 * load + 0.4 * rating;
            if (score > bestScore) { bestScore = score; best = w; }
        }
        if (best == null) throw new BizException("当前无可用维修员");
        return assign(orderId, best.getId());
    }

    @Transactional
    public Long assign(Long orderId, Long workerId) {
        BizRepairOrder o = new BizRepairOrder();
        o.setId(orderId); o.setWorkerId(workerId); o.setStatus(1); o.setAssignTime(new Date());
        orderMapper.update(o);
        workerMapper.incLoad(workerId);
        return orderId;
    }

    @Transactional
    public void accept(Long orderId, Long workerId) {
        BizRepairOrder o = orderMapper.findById(orderId);
        if (o == null) throw new BizException("工单不存在");
        if (!workerId.equals(o.getWorkerId())) throw new BizException("不是您的工单");
        BizRepairOrder upd = new BizRepairOrder();
        upd.setId(orderId); upd.setStatus(2);
        orderMapper.update(upd);
    }

    @Transactional
    public void reject(Long orderId, Long workerId) {
        BizRepairOrder o = orderMapper.findById(orderId);
        if (o == null) throw new BizException("工单不存在");
        BizRepairOrder upd = new BizRepairOrder();
        upd.setId(orderId); upd.setStatus(0); upd.setWorkerId(0L);
        orderMapper.update(upd);
        workerMapper.decLoad(workerId);
    }

    @Transactional
    public void finish(Long orderId, BizRepairRecord record, List<String> beforeImgs, List<String> afterImgs) {
        BizRepairOrder o = orderMapper.findById(orderId);
        if (o == null) throw new BizException("工单不存在");
        record.setOrderId(orderId);
        record.setWorkerId(o.getWorkerId());
        recordMapper.insert(record);
        if (beforeImgs != null) for (String u : beforeImgs) {
            BizRepairImage i = new BizRepairImage(); i.setOrderId(orderId); i.setUrl(u); i.setType(1); imageMapper.insert(i);
        }
        if (afterImgs != null) for (String u : afterImgs) {
            BizRepairImage i = new BizRepairImage(); i.setOrderId(orderId); i.setUrl(u); i.setType(2); imageMapper.insert(i);
        }
        BizRepairOrder upd = new BizRepairOrder();
        upd.setId(orderId); upd.setStatus(3); upd.setFinishTime(new Date());
        orderMapper.update(upd);
        workerMapper.incFinish(o.getWorkerId());
    }

    @Transactional
    public void cancel(Long orderId, Long userId) {
        BizRepairOrder o = orderMapper.findById(orderId);
        if (o == null) throw new BizException("工单不存在");
        if (!userId.equals(o.getUserId())) throw new BizException("无权操作");
        if (o.getStatus() != 0) throw new BizException("仅待派单工单可取消");
        BizRepairOrder upd = new BizRepairOrder();
        upd.setId(orderId); upd.setStatus(5);
        orderMapper.update(upd);
    }

    private String buildOrderNo() {
        return "R" + new java.text.SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
                + (int) (Math.random() * 900 + 100);
    }
}
