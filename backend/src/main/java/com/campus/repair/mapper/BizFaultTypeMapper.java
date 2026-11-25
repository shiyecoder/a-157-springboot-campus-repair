package com.campus.repair.mapper;

import com.campus.repair.entity.BizFaultType;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface BizFaultTypeMapper {
    List<BizFaultType> listAll();
    BizFaultType findById(@Param("id") Long id);
    int insert(BizFaultType t);
    int update(BizFaultType t);
    int delete(@Param("id") Long id);
}
