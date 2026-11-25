package com.campus.repair.mapper;

import com.campus.repair.entity.BizNotice;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface BizNoticeMapper {
    List<BizNotice> page(@Param("title") String title);
    List<BizNotice> latest(@Param("limit") int limit);
    BizNotice findById(@Param("id") Long id);
    int insert(BizNotice n);
    int update(BizNotice n);
    int delete(@Param("id") Long id);
}
