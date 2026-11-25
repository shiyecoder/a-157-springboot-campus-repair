package com.campus.repair.mapper;

import com.campus.repair.entity.BizRepairRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BizRepairRecordMapper {
    int insert(BizRepairRecord r);
    List<BizRepairRecord> findByOrder(@Param("orderId") Long orderId);
}
