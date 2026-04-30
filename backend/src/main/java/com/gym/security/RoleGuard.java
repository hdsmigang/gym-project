package com.gym.security;

import com.gym.common.BizException;
import com.gym.common.ResultCode;

import java.util.Set;

public final class RoleGuard {

    public static final String ADMIN = "ADMIN";
    public static final String STAFF = "STAFF";
    public static final String MEMBER = "MEMBER";

    private RoleGuard() {}

    public static UserContext.CurrentUser require(String... roles) {
        UserContext.CurrentUser u = UserContext.get();
        if (u == null) throw new BizException(ResultCode.UNAUTHORIZED);
        Set<String> allowed = Set.of(roles);
        if (!allowed.contains(u.getRole())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return u;
    }

    public static UserContext.CurrentUser requireAdmin() {
        return require(ADMIN);
    }

    public static UserContext.CurrentUser requireMember() {
        return require(MEMBER);
    }
}
