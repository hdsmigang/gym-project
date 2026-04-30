package com.gym.dto.order;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "会员报名课程")
public class OrderEnrollRequest {

    @NotNull
    @Schema(description = "课程 ID")
    private Long courseId;
}
