package com.gym.security;

import com.gym.common.BizException;
import com.gym.common.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    private static final Set<String> ALLOWED_ROLES = Set.of("ADMIN", "STAFF");

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) {
        if (!(handler instanceof HandlerMethod)) return true;
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) return true;

        UserContext.CurrentUser u = UserContext.get();
        if (u == null) throw new BizException(ResultCode.UNAUTHORIZED);
        if (!ALLOWED_ROLES.contains(u.getRole())) {
            throw new BizException(ResultCode.FORBIDDEN);
        }
        return true;
    }
}
