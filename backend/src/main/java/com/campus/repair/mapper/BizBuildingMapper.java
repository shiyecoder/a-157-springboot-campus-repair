package com.campus.repair.mapper;

import com.campus.repair.entity.BizBuilding;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizBuildingMapper {
    List<BizBuilding> listAll();
    List<BizBuilding> page(@Param("name") String name, @Param("area") String area);
    BizBuilding findById(@Param("id") Long id);
    int insert(BizBuilding b);
    int update(BizBuilding b);
    int delete(@Param("id") Long id);
}
