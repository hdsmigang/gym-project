package com.gym.controller;

import com.gym.common.PageVO;
import com.gym.common.Result;
import com.gym.config.ReservationProperties;
import com.gym.dto.reservation.AvailabilityVO;
import com.gym.dto.reservation.ReservationCreateRequest;
import com.gym.dto.reservation.ReservationQuery;
import com.gym.entity.Reservation;
import com.gym.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "40-健身预约(会员)")
@RestController
@RequestMapping("/me/reservations")
@RequiredArgsConstructor
public class MyReservationController {

    private final ReservationService reservationService;
    private final ReservationProperties props;

    @Operation(summary = "可预约时段列表 (静态配置)")
    @GetMapping("/slots")
    public Result<List<String>> slots() {
        return Result.success(props.getSlots());
    }

    @Operation(summary = "某日各时段可用情况")
    @GetMapping("/availability")
    public Result<AvailabilityVO> availability(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(reservationService.availability(date));
    }

    @Operation(summary = "预约时段")
    @PostMapping
    public Result<Reservation> book(@Valid @RequestBody ReservationCreateRequest req) {
        return Result.success(reservationService.book(req));
    }

    @Operation(summary = "我的预约分页")
    @GetMapping
    public Result<PageVO<Reservation>> myList(ReservationQuery q) {
        return Result.success(reservationService.myReservations(q));
    }

    @Operation(summary = "取消预约")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        reservationService.cancelByMember(id);
        return Result.success();
    }
}
