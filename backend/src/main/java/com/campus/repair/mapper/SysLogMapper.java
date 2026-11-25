package com.campus.repair.mapper;

import com.campus.repair.entity.SysLoginLog;
import com.campus.repair.entity.SysOperLog;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface SysLogMapper {
    int insertLogin(SysLoginLog l);
    List<SysLoginLog> pageLogin(@Param("username") String username);
    int insertOper(SysOperLog l);
    List<SysOperLog> pageOper(@Param("username") String username, @Param("module") String module);
}
