package com.gym.dto.reservation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "会员预约时段")
public class ReservationCreateRequest {

    @NotNull
    @Schema(description = "预约日期 yyyy-MM-dd", example = "2026-04-25")
    private LocalDate reserveDate;

    @NotBlank
    @Schema(description = "时段，必须在配置 gym.reservation.slots 中", example = "09:00-10:00")
    private String timeSlot;

    @Schema(description = "备注 (可选)")
    private String remark;
}
