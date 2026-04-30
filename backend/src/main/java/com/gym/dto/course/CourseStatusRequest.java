package com.gym.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
@Schema(description = "切换课程状态")
public class CourseStatusRequest {

    @NotBlank
    @Pattern(regexp = "^(OPEN|CLOSED|FINISHED)$")
    @Schema(description = "OPEN / CLOSED / FINISHED")
    private String status;
}
