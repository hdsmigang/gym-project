package com.gym.controller.admin;

import com.gym.common.PageVO;
import com.gym.common.Result;
import com.gym.dto.staff.StaffCreateRequest;
import com.gym.dto.staff.StaffQuery;
import com.gym.dto.staff.StaffStatusRequest;
import com.gym.dto.staff.StaffUpdateRequest;
import com.gym.entity.SysUser;
import com.gym.security.RoleGuard;
import com.gym.service.StaffService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "11-员工管理(管理端)", description = "ADMIN 维护员工/管理员账号")
@RestController
@RequestMapping("/admin/staff")
@RequiredArgsConstructor
public class AdminStaffController {

    private final StaffService staffService;

    @Operation(summary = "员工分页查询 (ADMIN/STAFF)")
    @GetMapping
    public Result<PageVO<SysUser>> page(StaffQuery q) {
        return Result.success(staffService.page(q));
    }

    @Operation(summary = "员工详情 (ADMIN/STAFF)")
    @GetMapping("/{id}")
    public Result<SysUser> detail(@PathVariable Long id) {
        return Result.success(staffService.detail(id));
    }

    @Operation(summary = "新建员工 (ADMIN only)")
    @PostMapping
    public Result<SysUser> create(@Valid @RequestBody StaffCreateRequest req) {
        RoleGuard.requireAdmin();
        return Result.success(staffService.create(req));
    }

    @Operation(summary = "编辑员工 (ADMIN only)")
    @PutMapping("/{id}")
    public Result<SysUser> update(@PathVariable Long id, @Valid @RequestBody StaffUpdateRequest req) {
        RoleGuard.requireAdmin();
        return Result.success(staffService.update(id, req));
    }

    @Operation(summary = "启用/禁用员工 (ADMIN only)")
    @PatchMapping("/{id}/status")
    public Result<Void> changeStatus(@PathVariable Long id, @Valid @RequestBody StaffStatusRequest req) {
        RoleGuard.requireAdmin();
        staffService.changeStatus(id, req.getStatus());
        return Result.success();
    }

    @Operation(summary = "重置员工密码 (ADMIN only)")
    @PostMapping("/{id}/reset-password")
    public Result<Map<String, String>> resetPassword(@PathVariable Long id,
                                                     @RequestParam(required = false) String newPassword) {
        RoleGuard.requireAdmin();
        return Result.success(Map.of("newPassword", staffService.resetPassword(id, newPassword)));
    }

    @Operation(summary = "删除员工 (ADMIN only, 不能删自己/最后一个 ADMIN)")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        RoleGuard.requireAdmin();
        staffService.delete(id);
        return Result.success();
    }
}
