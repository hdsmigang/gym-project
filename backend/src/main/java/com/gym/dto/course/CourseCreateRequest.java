package com.gym.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "新建课程")
public class CourseCreateRequest {

    @NotBlank
    @Size(max = 128)
    private String name;

    @Schema(description = "教练 sys_user.id")
    private Long coachId;

    private String description;

    @NotNull
    @Min(1)
    private Integer capacity;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    private LocalDateTime endTime;

    private String location;

    @NotNull
    @DecimalMin(value = "0.00")
    private BigDecimal price;
}
