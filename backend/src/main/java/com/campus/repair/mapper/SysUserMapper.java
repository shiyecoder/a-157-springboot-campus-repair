package com.campus.repair.mapper;

import com.campus.repair.entity.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysUserMapper {
    SysUser findByUsername(@Param("username") String username);
    SysUser findById(@Param("id") Long id);
    List<SysUser> page(@Param("username") String username,
                       @Param("realName") String realName,
                       @Param("roleCode") String roleCode);
    int insert(SysUser u);
    int update(SysUser u);
    int updatePassword(@Param("id") Long id, @Param("password") String password);
    int updateAvatar(@Param("id") Long id, @Param("avatar") String avatar);
    int delete(@Param("id") Long id);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    long count();
    int countByDate(@Param("days") int days);
}
