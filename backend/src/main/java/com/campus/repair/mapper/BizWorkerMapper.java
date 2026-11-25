package com.campus.repair.mapper;

import com.campus.repair.entity.BizWorker;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface BizWorkerMapper {
    List<BizWorker> listAll();
    List<BizWorker> page(@Param("name") String name, @Param("area") String area);
    BizWorker findById(@Param("id") Long id);
    BizWorker findByUserId(@Param("userId") Long userId);
    int insert(BizWorker w);
    int update(BizWorker w);
    int delete(@Param("id") Long id);
    int incLoad(@Param("id") Long id);
    int decLoad(@Param("id") Long id);
    int incFinish(@Param("id") Long id);

    /** 工作量 Top N */
    List<Map<String, Object>> workloadTop(@Param("limit") int limit);
}
