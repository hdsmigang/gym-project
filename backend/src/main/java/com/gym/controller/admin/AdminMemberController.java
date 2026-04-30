package com.gym.controller.admin;

import com.gym.common.PageVO;
import com.gym.common.Result;
import com.gym.dto.member.*;
import com.gym.entity.Member;
import com.gym.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "10-会员管理(管理端)", description = "ADMIN/STAFF 维护会员")
@RestController
@RequestMapping("/admin/members")
@RequiredArgsConstructor
public class AdminMemberController {

    private final MemberService memberService;

    @Operation(summary = "分页查询会员")
    @GetMapping
    public Result<PageVO<Member>> page(MemberQuery query) {
        return Result.success(memberService.page(query));
    }

    @Operation(summary = "会员详情")
    @GetMapping("/{id}")
    public Result<Member> detail(@PathVariable Long id) {
        return Result.success(memberService.detail(id));
    }

    @Operation(summary = "新建会员")
    @PostMapping
    public Result<Member> create(@Valid @RequestBody MemberCreateRequest req) {
        return Result.success(memberService.createByAdmin(req));
    }

    @Operation(summary = "编辑会员")
    @PutMapping("/{id}")
    public Result<Member> update(@PathVariable Long id, @Valid @RequestBody MemberUpdateRequest req) {
        return Result.success(memberService.updateByAdmin(id, req));
    }

    @Operation(summary = "启用/禁用会员")
    @PatchMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @Valid @RequestBody MemberStatusRequest req) {
        memberService.changeStatus(id, req.getStatus());
        return Result.success();
    }

    @Operation(summary = "重置会员密码 (返回新密码)")
    @PostMapping("/{id}/reset-password")
    public Result<Map<String, String>> resetPassword(@PathVariable Long id,
                                                     @RequestParam(required = false) String newPassword) {
        String pwd = memberService.resetPassword(id, newPassword);
        return Result.success(Map.of("newPassword", pwd));
    }

    @Operation(summary = "删除会员 (逻辑删除)")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        memberService.delete(id);
        return Result.success();
    }
}
