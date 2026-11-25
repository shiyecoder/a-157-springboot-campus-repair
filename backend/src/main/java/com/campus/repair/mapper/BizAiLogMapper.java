package com.campus.repair.mapper;

import com.campus.repair.entity.BizAiLog;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BizAiLogMapper {
    int insert(BizAiLog l);
    List<BizAiLog> page(@Param("apiType") String apiType);
    long count();
    long countSuccess();
}
