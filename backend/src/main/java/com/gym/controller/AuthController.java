package com.gym.controller;

import com.gym.common.Result;
import com.gym.dto.auth.LoginRequest;
import com.gym.dto.auth.LoginResponse;
import com.gym.dto.auth.RegisterMemberRequest;
import com.gym.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "01-鉴权", description = "登录、注册（无需 token）")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@SecurityRequirements
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "管理员/员工登录")
    @PostMapping("/admin/login")
    public Result<LoginResponse> adminLogin(@Valid @RequestBody LoginRequest req) {
        return Result.success(authService.adminLogin(req));
    }

    @Operation(summary = "会员登录")
    @PostMapping("/member/login")
    public Result<LoginResponse> memberLogin(@Valid @RequestBody LoginRequest req) {
        return Result.success(authService.memberLogin(req));
    }

    @Operation(summary = "会员注册")
    @PostMapping("/member/register")
    public Result<LoginResponse> memberRegister(@Valid @RequestBody RegisterMemberRequest req) {
        return Result.success(authService.memberRegister(req));
    }
}
