package com.campus.repair.service;

import cn.hutool.core.util.StrUtil;
import com.campus.repair.common.BizException;
import com.campus.repair.entity.SysLoginLog;
import com.campus.repair.entity.SysRole;
import com.campus.repair.entity.SysUser;
import com.campus.repair.config.JwtUtil;
import com.campus.repair.mapper.SysLogMapper;
import com.campus.repair.mapper.SysRoleMapper;
import com.campus.repair.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证服务
 */
@Slf4j
@Service
public class AuthService {

    @Autowired private SysUserMapper userMapper;
    @Autowired private SysRoleMapper roleMapper;
    @Autowired private SysLogMapper logMapper;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private PasswordEncoder encoder;

    @Transactional
    public Map<String, Object> login(String username, String password, HttpServletRequest req) {
        SysUser u = userMapper.findByUsername(username);
        SysLoginLog log = new SysLoginLog();
        log.setUsername(username);
        log.setIp(req.getRemoteAddr());
        log.setUa(req.getHeader("User-Agent"));
        if (u == null || !encoder.matches(password, u.getPassword())) {
            log.setStatus(0); log.setMsg("用户名或密码错误");
            logMapper.insertLogin(log);
            throw new BizException("用户名或密码错误");
        }
        if (u.getStatus() == 0) {
            log.setStatus(0); log.setMsg("账号已禁用");
            logMapper.insertLogin(log);
            throw new BizException("账号已禁用");
        }
        log.setStatus(1); log.setMsg("成功");
        logMapper.insertLogin(log);

        String roleCode = u.getRoleCode() != null ? u.getRoleCode() : "student";
        String token = jwtUtil.generate(u.getId(), u.getUsername(), roleCode);

        Map<String, Object> res = new HashMap<>();
        res.put("token", token);
        u.setPassword(null);
        res.put("user", u);
        return res;
    }

    @Transactional
    public Long register(SysUser u) {
        if (StrUtil.isBlank(u.getUsername()) || StrUtil.isBlank(u.getPassword())) {
            throw new BizException("用户名密码不能为空");
        }
        if (userMapper.findByUsername(u.getUsername()) != null) {
            throw new BizException("用户名已存在");
        }
        u.setPassword(encoder.encode(u.getPassword()));
        u.setStatus(1);
        userMapper.insert(u);
        // 默认角色：学生
        SysRole student = roleMapper.findByCode("student");
        if (student != null) {
            roleMapper.insertUserRole(u.getId(), student.getId());
        }
        return u.getId();
    }

    public Map<String, Object> getUserInfo(Long userId) {
        SysUser u = userMapper.findById(userId);
        if (u == null) throw new BizException("用户不存在");
        u.setPassword(null);
        List<SysRole> roles = roleMapper.findByUserId(userId);
        Map<String, Object> res = new HashMap<>();
        res.put("user", u);
        res.put("roles", roles);
        return res;
    }
}
