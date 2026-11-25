package com.campus.repair.controller;

import com.campus.repair.common.R;
import com.campus.repair.common.UserContext;
import com.campus.repair.entity.SysMenu;
import com.campus.repair.entity.SysUser;
import com.campus.repair.service.AuthService;
import com.campus.repair.service.FileService;
import com.campus.repair.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.campus.repair.mapper.SysUserMapper;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证 / 个人信息
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired private AuthService authService;
    @Autowired private MenuService menuService;
    @Autowired private FileService fileService;
    @Autowired private SysUserMapper userMapper;
    @Autowired private PasswordEncoder encoder;

    /** 登录 */
    @PostMapping("/login")
    public R<?> login(@RequestBody Map<String, String> body, HttpServletRequest req) {
        return R.ok(authService.login(body.get("username"), body.get("password"), req));
    }

    /** 注册 */
    @PostMapping("/register")
    public R<?> register(@RequestBody SysUser u) {
        return R.ok(authService.register(u));
    }

    /** 获取当前用户 (需登录) */
    @GetMapping("/info")
    public R<?> info() {
        Long uid = UserContext.userId();
        if (uid == null) return R.fail(401, "未登录");
        Map<String, Object> data = authService.getUserInfo(uid);
        // 菜单 & 权限
        String roleCode = UserContext.get().getRoleCode();
        List<SysMenu> menus = menuService.buildTreeByRole(roleCode);
        data.put("menus", menus);
        data.put("perms", menuService.getPerms(uid));
        return R.ok(data);
    }

    /** 退出 */
    @PostMapping("/logout")
    public R<?> logout() { return R.ok(); }

    /** 修改个人信息 */
    @PutMapping("/profile")
    public R<?> updateProfile(@RequestBody SysUser u) {
        u.setId(UserContext.userId());
        userMapper.update(u);
        return R.ok();
    }

    /** 修改密码 */
    @PutMapping("/password")
    public R<?> changePassword(@RequestBody Map<String, String> body) {
        Long uid = UserContext.userId();
        SysUser u = userMapper.findById(uid);
        if (!encoder.matches(body.get("oldPassword"), u.getPassword())) return R.fail("原密码错误");
        userMapper.updatePassword(uid, encoder.encode(body.get("newPassword")));
        return R.ok();
    }

    /** 上传头像 */
    @PostMapping("/avatar")
    public R<?> uploadAvatar(@RequestParam("file") MultipartFile file) {
        String url = fileService.upload(file);
        userMapper.updateAvatar(UserContext.userId(), url);
        Map<String, String> r = new HashMap<>();
        r.put("url", url);
        return R.ok(r);
    }
}
