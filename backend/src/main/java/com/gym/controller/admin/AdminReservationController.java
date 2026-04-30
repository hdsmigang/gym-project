package com.gym.controller.admin;

import com.gym.common.PageVO;
import com.gym.common.Result;
import com.gym.dto.reservation.ReservationQuery;
import com.gym.entity.Reservation;
import com.gym.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "41-健身预约(管理端)")
@RestController
@RequestMapping("/admin/reservations")
@RequiredArgsConstructor
public class AdminReservationController {

    private final ReservationService reservationService;

    @Operation(summary = "预约分页")
    @GetMapping
    public Result<PageVO<Reservation>> page(ReservationQuery q) {
        return Result.success(reservationService.adminPage(q));
    }

    @Operation(summary = "标记为已使用")
    @PatchMapping("/{id}/used")
    public Result<Void> markUsed(@PathVariable Long id) {
        reservationService.markUsed(id);
        return Result.success();
    }

    @Operation(summary = "删除预约 (逻辑)")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        reservationService.deleteByAdmin(id);
        return Result.success();
    }
}
