package com.campus.repair.controller;

import com.campus.repair.common.PageResult;
import com.campus.repair.common.R;
import com.campus.repair.entity.SysRole;
import com.campus.repair.entity.SysUser;
import com.campus.repair.mapper.SysRoleMapper;
import com.campus.repair.mapper.SysUserMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户管理
 */
@RestController
@RequestMapping("/sys/user")
public class SysUserController {

    @Autowired private SysUserMapper userMapper;
    @Autowired private SysRoleMapper roleMapper;
    @Autowired private PasswordEncoder encoder;

    @GetMapping("/page")
    public R<PageResult<SysUser>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String username,
                                       @RequestParam(required = false) String realName,
                                       @RequestParam(required = false) String roleCode) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = userMapper.page(username, realName, roleCode);
        list.forEach(u -> u.setPassword(null));
        PageInfo<SysUser> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }

    @GetMapping("/{id}")
    public R<?> get(@PathVariable Long id) {
        SysUser u = userMapper.findById(id);
        if (u != null) u.setPassword(null);
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("user", u);
        data.put("roles", roleMapper.findByUserId(id));
        return R.ok(data);
    }

    @Transactional
    @PostMapping
    public R<?> add(@RequestBody Map<String, Object> body) {
        SysUser u = parse(body);
        u.setPassword(encoder.encode(u.getPassword() == null ? "123456" : u.getPassword()));
        if (u.getStatus() == null) u.setStatus(1);
        userMapper.insert(u);
        Long roleId = body.get("roleId") == null ? null : Long.valueOf(body.get("roleId").toString());
        if (roleId != null) {
            roleMapper.deleteUserRoleByUser(u.getId());
            roleMapper.insertUserRole(u.getId(), roleId);
        }
        return R.ok(u.getId());
    }

    @Transactional
    @PutMapping
    public R<?> update(@RequestBody Map<String, Object> body) {
        SysUser u = parse(body);
        userMapper.update(u);
        Long roleId = body.get("roleId") == null ? null : Long.valueOf(body.get("roleId").toString());
        if (roleId != null) {
            roleMapper.deleteUserRoleByUser(u.getId());
            roleMapper.insertUserRole(u.getId(), roleId);
        }
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        roleMapper.deleteUserRoleByUser(id);
        userMapper.delete(id); return R.ok();
    }

    @PutMapping("/status/{id}/{status}")
    public R<?> changeStatus(@PathVariable Long id, @PathVariable Integer status) {
        userMapper.updateStatus(id, status); return R.ok();
    }

    @PutMapping("/reset/{id}")
    public R<?> reset(@PathVariable Long id) {
        userMapper.updatePassword(id, encoder.encode("123456")); return R.ok();
    }

    private SysUser parse(Map<String, Object> body) {
        SysUser u = new SysUser();
        if (body.get("id") != null) u.setId(Long.valueOf(body.get("id").toString()));
        u.setUsername((String) body.get("username"));
        u.setPassword((String) body.get("password"));
        u.setRealName((String) body.get("realName"));
        u.setPhone((String) body.get("phone"));
        u.setEmail((String) body.get("email"));
        if (body.get("gender") != null) u.setGender(Integer.valueOf(body.get("gender").toString()));
        u.setClassName((String) body.get("className"));
        u.setDorm((String) body.get("dorm"));
        if (body.get("status") != null) u.setStatus(Integer.valueOf(body.get("status").toString()));
        u.setRemark((String) body.get("remark"));
        u.setAvatar((String) body.get("avatar"));
        return u;
    }
}
