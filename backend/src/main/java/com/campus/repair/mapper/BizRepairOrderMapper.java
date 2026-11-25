package com.campus.repair.mapper;

import com.campus.repair.entity.BizRepairOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface BizRepairOrderMapper {
    List<BizRepairOrder> page(@Param("status") Integer status,
                              @Param("faultTypeId") Long faultTypeId,
                              @Param("userId") Long userId,
                              @Param("workerId") Long workerId,
                              @Param("kw") String kw,
                              @Param("startDate") String startDate,
                              @Param("endDate") String endDate);
    BizRepairOrder findById(@Param("id") Long id);
    BizRepairOrder findByOrderNo(@Param("orderNo") String orderNo);
    int insert(BizRepairOrder o);
    int update(BizRepairOrder o);
    int delete(@Param("id") Long id);

    /** 数据看板统计 */
    long countAll();
    long countByStatus(@Param("status") Integer status);
    long countToday();
    List<Map<String, Object>> trend30();         // 最近30天每天工单数
    List<Map<String, Object>> faultTypeStat();   // 故障类型分布
    List<Map<String, Object>> buildingStat();    // 楼宇报修
    List<Map<String, Object>> statusStat();      // 状态分布
    List<Map<String, Object>> aiAccuracyStat();  // AI 调用 & 准确率(用 success 比例)
}
