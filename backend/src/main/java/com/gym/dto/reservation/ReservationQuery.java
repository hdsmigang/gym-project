package com.gym.dto.reservation;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "预约分页查询")
public class ReservationQuery {
    private long page = 1;
    private long size = 10;

    @Schema(description = "BOOKED / CANCELLED / USED")
    private String status;

    @Schema(description = "会员 ID (管理端使用)")
    private Long memberId;

    @Schema(description = "起始日期 (含)")
    private LocalDate dateFrom;

    @Schema(description = "结束日期 (含)")
    private LocalDate dateTo;
}
