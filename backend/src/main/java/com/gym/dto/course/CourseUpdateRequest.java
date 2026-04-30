package com.gym.dto.course;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "编辑课程")
public class CourseUpdateRequest {

    private String name;
    private Long coachId;
    private String description;

    @Min(1)
    private Integer capacity;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String location;

    @DecimalMin(value = "0.00")
    private BigDecimal price;
}
