package com.campus.repair.service;

import com.campus.repair.entity.SysMenu;
import com.campus.repair.mapper.SysMenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务：构建动态路由树
 */
@Service
public class MenuService {

    @Autowired private SysMenuMapper menuMapper;

    public List<SysMenu> buildTreeByRole(String roleCode) {
        List<SysMenu> list = menuMapper.findByRoleCode(roleCode);
        return buildTree(list, 0L);
    }

    public List<SysMenu> buildTreeAll() {
        return buildTree(menuMapper.listAll(), 0L);
    }

    private List<SysMenu> buildTree(List<SysMenu> all, Long parentId) {
        List<SysMenu> result = new ArrayList<>();
        for (SysMenu m : all) {
            if (parentId.equals(m.getParentId())) {
                m.setChildren(buildTree(all, m.getId()));
                result.add(m);
            }
        }
        return result;
    }

    public List<String> getPerms(Long userId) {
        return menuMapper.findPermsByUserId(userId);
    }

    public List<Long> getCheckedKeys(Long roleId) {
        // 此处简化：不区分半选
        return null;
    }
}
