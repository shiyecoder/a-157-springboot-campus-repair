package com.campus.repair.controller;

import com.campus.repair.common.PageResult;
import com.campus.repair.common.R;
import com.campus.repair.entity.SysRole;
import com.campus.repair.mapper.SysRoleMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理
 */
@RestController
@RequestMapping("/sys/role")
public class SysRoleController {

    @Autowired private SysRoleMapper roleMapper;

    @GetMapping("/page")
    public R<PageResult<SysRole>> page(@RequestParam(defaultValue = "1") int pageNum,
                                       @RequestParam(defaultValue = "10") int pageSize,
                                       @RequestParam(required = false) String roleName) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = roleMapper.page(roleName);
        PageInfo<SysRole> info = new PageInfo<>(list);
        return R.ok(PageResult.of(info.getList(), info.getTotal()));
    }

    @GetMapping("/list")
    public R<List<SysRole>> all() { return R.ok(roleMapper.listAll()); }

    @PostMapping
    public R<?> add(@RequestBody SysRole r) {
        if (r.getStatus() == null) r.setStatus(1);
        roleMapper.insert(r); return R.ok(r.getId());
    }

    @PutMapping
    public R<?> update(@RequestBody SysRole r) { roleMapper.update(r); return R.ok(); }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) {
        roleMapper.deleteRoleMenu(id);
        roleMapper.delete(id); return R.ok();
    }

    /** 获取角色已分配菜单 id */
    @GetMapping("/menu/{roleId}")
    public R<List<Long>> getMenuIds(@PathVariable Long roleId) {
        return R.ok(roleMapper.findMenuIdsByRoleId(roleId));
    }

    /** 分配菜单 */
    @Transactional
    @PutMapping("/menu")
    public R<?> assignMenu(@RequestBody Map<String, Object> body) {
        Long roleId = Long.valueOf(body.get("roleId").toString());
        List<?> menuIds = (List<?>) body.get("menuIds");
        roleMapper.deleteRoleMenu(roleId);
        if (menuIds != null) for (Object id : menuIds) {
            roleMapper.insertRoleMenu(roleId, Long.valueOf(id.toString()));
        }
        return R.ok();
    }
}
