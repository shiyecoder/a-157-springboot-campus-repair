package com.campus.repair.config;

import com.campus.repair.common.R;
import com.campus.repair.common.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;

/**
 * JWT 鉴权拦截器
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return reject(response, "未登录或token无效");
        }
        try {
            Claims c = jwtUtil.parse(auth.substring(7));
            Long uid = c.get("uid", Number.class).longValue();
            String username = c.get("username", String.class);
            String role = c.get("role", String.class);
            UserContext.set(new UserContext.LoginUser(uid, username, role));
            return true;
        } catch (Exception e) {
            return reject(response, "token解析失败: " + e.getMessage());
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse rsp, Object h, Exception e) {
        UserContext.clear();
    }

    private boolean reject(HttpServletResponse response, String msg) throws Exception {
        response.setStatus(401);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(new ObjectMapper().writeValueAsString(R.fail(401, msg)));
        return false;
    }
}
