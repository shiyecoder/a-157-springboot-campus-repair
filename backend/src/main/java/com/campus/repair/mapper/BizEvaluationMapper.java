package com.campus.repair.mapper;

import com.campus.repair.entity.BizEvaluation;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BizEvaluationMapper {
    List<BizEvaluation> page(@Param("workerId") Long workerId, @Param("score") Integer score);
    BizEvaluation findByOrder(@Param("orderId") Long orderId);
    int insert(BizEvaluation e);
    int updateVisible(@Param("id") Long id, @Param("visible") Integer visible);
    int delete(@Param("id") Long id);
    Double avgScoreByWorker(@Param("workerId") Long workerId);
}
