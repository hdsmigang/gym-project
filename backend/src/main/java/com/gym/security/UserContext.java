package com.gym.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

public class UserContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    public static void set(CurrentUser u) { HOLDER.set(u); }
    public static CurrentUser get() { return HOLDER.get(); }
    public static void clear() { HOLDER.remove(); }

    public static Long requireUserId() {
        CurrentUser u = HOLDER.get();
        if (u == null) throw new IllegalStateException("no user in context");
        return u.getUserId();
    }

    @Data
    @Builder
    @AllArgsConstructor
    public static class CurrentUser {
        private Long userId;
        /** ADMIN / STAFF / MEMBER */
        private String role;
        private String username;
    }
}
