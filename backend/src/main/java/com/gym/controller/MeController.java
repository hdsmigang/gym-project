package com.gym.controller;

import com.gym.common.Result;
import com.gym.dto.member.MemberPasswordChangeRequest;
import com.gym.dto.member.MemberProfileUpdateRequest;
import com.gym.entity.Member;
import com.gym.security.UserContext;
import com.gym.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "02-当前用户", description = "已登录用户自身相关")
@RestController
@RequestMapping("/me")
@RequiredArgsConstructor
public class MeController {

    private final MemberService memberService;

    @Operation(summary = "获取当前登录用户信息(token 解析后的精简身份)")
    @GetMapping("/info")
    public Result<UserContext.CurrentUser> info() {
        return Result.success(UserContext.get());
    }

    @Operation(summary = "获取当前会员的完整资料 (仅 MEMBER)")
    @GetMapping("/profile")
    public Result<Member> profile() {
        return Result.success(memberService.myProfile());
    }

    @Operation(summary = "修改当前会员资料 (仅 MEMBER)")
    @PutMapping("/profile")
    public Result<Member> updateProfile(@Valid @RequestBody MemberProfileUpdateRequest req) {
        return Result.success(memberService.updateMyProfile(req));
    }

    @Operation(summary = "修改当前会员密码 (仅 MEMBER)")
    @PutMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody MemberPasswordChangeRequest req) {
        memberService.changeMyPassword(req);
        return Result.success();
    }
}
