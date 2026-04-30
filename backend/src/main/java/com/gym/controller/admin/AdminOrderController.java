package com.gym.controller.admin;

import com.gym.common.PageVO;
import com.gym.common.Result;
import com.gym.dto.order.OrderQuery;
import com.gym.entity.CourseOrder;
import com.gym.service.CourseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "31-报名订单(管理端)")
@RestController
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final CourseOrderService orderService;

    @Operation(summary = "订单分页")
    @GetMapping
    public Result<PageVO<CourseOrder>> page(OrderQuery q) {
        return Result.success(orderService.adminPage(q));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<CourseOrder> detail(@PathVariable Long id) {
        return Result.success(orderService.detail(id));
    }

    @Operation(summary = "退款 (释放课程占位)")
    @PostMapping("/{id}/refund")
    public Result<Void> refund(@PathVariable Long id) {
        orderService.refund(id);
        return Result.success();
    }
}
