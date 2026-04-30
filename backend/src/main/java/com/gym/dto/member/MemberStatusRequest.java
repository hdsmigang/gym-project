package com.gym.dto.member;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "启用/禁用会员")
public class MemberStatusRequest {

    @NotNull
    @Schema(description = "1=启用, 0=禁用", example = "1")
    private Integer status;
}
