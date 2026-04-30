package com.gym.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "订单分页查询")
public class OrderQuery {

    private long page = 1;
    private long size = 10;

    @Schema(description = "PAID / CANCELLED / REFUNDED")
    private String status;

    @Schema(description = "会员 ID (管理端使用)")
    private Long memberId;

    @Schema(description = "课程 ID")
    private Long courseId;

    @Schema(description = "订单号 (精确)")
    private String orderNo;
}
