package com.campus.repair.mapper;

import com.campus.repair.entity.SysMenu;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysMenuMapper {
    List<SysMenu> listAll();
    List<SysMenu> findByRoleCode(@Param("roleCode") String roleCode);
    List<String> findPermsByUserId(@Param("userId") Long userId);
    SysMenu findById(@Param("id") Long id);
    int insert(SysMenu m);
    int update(SysMenu m);
    int delete(@Param("id") Long id);
}
