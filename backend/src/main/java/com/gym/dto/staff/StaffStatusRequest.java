package com.gym.dto.staff;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "启用/禁用员工")
public class StaffStatusRequest {

    @NotNull
    @Schema(description = "1=启用, 0=禁用")
    private Integer status;
}
