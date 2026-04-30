package com.gym.controller;

import com.gym.common.PageVO;
import com.gym.common.Result;
import com.gym.dto.order.OrderEnrollRequest;
import com.gym.dto.order.OrderQuery;
import com.gym.entity.CourseOrder;
import com.gym.service.CourseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "30-我的订单(会员)")
@RestController
@RequestMapping("/me/orders")
@RequiredArgsConstructor
public class MyOrderController {

    private final CourseOrderService orderService;

    @Operation(summary = "报名课程")
    @PostMapping
    public Result<CourseOrder> enroll(@Valid @RequestBody OrderEnrollRequest req) {
        return Result.success(orderService.enroll(req));
    }

    @Operation(summary = "我的订单分页")
    @GetMapping
    public Result<PageVO<CourseOrder>> myOrders(OrderQuery q) {
        return Result.success(orderService.myOrders(q));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<CourseOrder> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @Operation(summary = "取消订单 (开课前可取消)")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancelByMember(id);
        return Result.success();
    }
}
