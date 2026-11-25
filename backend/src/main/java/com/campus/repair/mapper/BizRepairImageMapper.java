package com.campus.repair.mapper;

import com.campus.repair.entity.BizRepairImage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BizRepairImageMapper {
    int insert(BizRepairImage i);
    int deleteByOrder(@Param("orderId") Long orderId);
    List<String> findUrls(@Param("orderId") Long orderId, @Param("type") Integer type);
    List<BizRepairImage> findByOrder(@Param("orderId") Long orderId);
}
