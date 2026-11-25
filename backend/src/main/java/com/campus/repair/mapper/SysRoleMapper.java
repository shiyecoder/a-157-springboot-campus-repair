package com.campus.repair.mapper;

import com.campus.repair.entity.SysRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysRoleMapper {
    List<SysRole> listAll();
    List<SysRole> page(@Param("roleName") String roleName);
    SysRole findById(@Param("id") Long id);
    SysRole findByCode(@Param("code") String code);
    int insert(SysRole r);
    int update(SysRole r);
    int delete(@Param("id") Long id);

    /** 查询用户拥有的角色 */
    List<SysRole> findByUserId(@Param("userId") Long userId);

    /** 用户-角色关联 */
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);
    int deleteUserRoleByUser(@Param("userId") Long userId);

    /** 角色-菜单关联 */
    int deleteRoleMenu(@Param("roleId") Long roleId);
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);
}
