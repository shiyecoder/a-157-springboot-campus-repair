package com.campus.repair.common;

/**
 * 当前登录用户上下文 (基于 ThreadLocal)
 */
public class UserContext {
    private static final ThreadLocal<LoginUser> CTX = new ThreadLocal<>();

    public static void set(LoginUser u) { CTX.set(u); }
    public static LoginUser get() { return CTX.get(); }
    public static Long userId() { return CTX.get() == null ? null : CTX.get().getId(); }
    public static void clear() { CTX.remove(); }

    public static class LoginUser {
        private Long id;
        private String username;
        private String roleCode;

        public LoginUser() {}
        public LoginUser(Long id, String username, String roleCode) {
            this.id = id; this.username = username; this.roleCode = roleCode;
        }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getRoleCode() { return roleCode; }
        public void setRoleCode(String roleCode) { this.roleCode = roleCode; }
    }
}
