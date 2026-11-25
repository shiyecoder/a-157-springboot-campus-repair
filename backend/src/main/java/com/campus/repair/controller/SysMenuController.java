package com.campus.repair.controller;

import com.campus.repair.common.R;
import com.campus.repair.entity.SysMenu;
import com.campus.repair.mapper.SysMenuMapper;
import com.campus.repair.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理
 */
@RestController
@RequestMapping("/sys/menu")
public class SysMenuController {

    @Autowired private SysMenuMapper menuMapper;
    @Autowired private MenuService menuService;

    @GetMapping("/tree")
    public R<List<SysMenu>> tree() { return R.ok(menuService.buildTreeAll()); }

    @GetMapping("/list")
    public R<List<SysMenu>> list() { return R.ok(menuMapper.listAll()); }

    @PostMapping
    public R<?> add(@RequestBody SysMenu m) {
        if (m.getStatus() == null) m.setStatus(1);
        if (m.getVisible() == null) m.setVisible(1);
        if (m.getParentId() == null) m.setParentId(0L);
        menuMapper.insert(m); return R.ok(m.getId());
    }

    @PutMapping
    public R<?> update(@RequestBody SysMenu m) { menuMapper.update(m); return R.ok(); }

    @DeleteMapping("/{id}")
    public R<?> delete(@PathVariable Long id) { menuMapper.delete(id); return R.ok(); }
}
